// 화면 공통 유틸

const csrfToken = () => decodeURIComponent(document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]+)/)?.[1] ?? '');

// fetch 래퍼: CSRF 헤더, JSON 바디, 401 → 로그인 이동, 실패 시 서버 message로 Error.
// ApiResponse{success,message,data}는 data만, DTO를 그대로 주는 API(참여)는 그대로 돌려준다.
async function api(url, { method = 'GET', body } = {}) {
    const headers = { 'X-XSRF-TOKEN': csrfToken() };
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    const res = await fetch(url, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
    if (res.status === 401 && !url.startsWith('/api/auth/')) {
        location.href = '/login?redirect=' + encodeURIComponent(location.pathname + location.search);
        throw new Error('로그인이 필요합니다.');
    }
    const json = await res.json().catch(() => null);
    if (!res.ok) throw Object.assign(new Error(json?.message ?? '요청에 실패했습니다.'), { status: res.status });
    return json && typeof json === 'object' && 'success' in json && 'data' in json ? json.data : json;
}

// textContent만 쓰므로 사용자 입력이 HTML로 해석되지 않는다.
function el(tag, cls, text) {
    const e = document.createElement(tag);
    if (cls) e.className = cls;
    if (text != null) e.textContent = text;
    return e;
}

const WEEK = ['일', '월', '화', '수', '목', '금', '토'];
function fmtDateTime(iso) {
    if (!iso) return '-';
    const d = new Date(iso);
    const h = d.getHours();
    return `${d.getMonth() + 1}월 ${d.getDate()}일(${WEEK[d.getDay()]}) ${h < 12 ? '오전' : '오후'} ${h % 12 || 12}:${String(d.getMinutes()).padStart(2, '0')}`;
}

// 2026.12.31 (index.html 에 fmtDate 가 따로 있어 이름을 다르게 둔다)
function fmtYmd(iso) {
    if (!iso) return '-';
    const d = new Date(iso);
    return `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}`;
}

function timeAgo(iso) {
    const sec = (Date.now() - new Date(iso)) / 1000;
    if (sec < 60) return '방금 전';
    if (sec < 3600) return `${Math.floor(sec / 60)}분 전`;
    if (sec < 86400) return `${Math.floor(sec / 3600)}시간 전`;
    return `${Math.floor(sec / 86400)}일 전`;
}

// 동네 인증: 브라우저 위치로 동네를 확인한다(좌표는 서버에 저장하지 않는다). 실패하면 안내 문구를 담은 Error
async function verifyRegion() {
    if (!navigator.geolocation) throw new Error('이 브라우저는 위치 확인을 지원하지 않아요.');
    const pos = await new Promise((resolve, reject) => navigator.geolocation.getCurrentPosition(resolve,
        () => reject(new Error('위치를 가져오지 못했어요. 브라우저 위치 권한을 확인해 주세요.')),
        { enableHighAccuracy: true, timeout: 10000 }));
    return api('/api/verifications/region', { method: 'POST', body: {
        latitude: pos.coords.latitude,
        longitude: pos.coords.longitude
    }});
}

const MATCH_TYPE = { MEETING: '미팅', BLIND_DATE: '소개팅' };
const POST_STATUS = { RECRUITING: '모집 중', CLOSED: '모집 마감', CANCELLED: '모집 취소' };

// 주선자 평가 가능 여부 (서버 HostService.rateHost 와 같은 기준). 이미 평가했는지는 제출할 때 서버가 확인한다
const canRateHost = (post, participationStatus) => participationStatus === 'ACCEPTED'
    && post?.matchType === 'MEETING' && post.status !== 'CANCELLED' && new Date(post.meetAt) <= new Date();

// ponytail: 작성자 필터 API가 없어 전체 목록을 훑는다. 글이 많아지면 내 글 조회 API로 교체
async function fetchPosts() {
    const posts = [];
    for (let page = 0, total = 1; page < total; page++) {
        const data = await api(`/api/posts?page=${page}&size=100`);
        posts.push(...data.content);
        total = data.totalPages;
    }
    return posts;
}

// 신청 응답에는 글 정보가 없어 글 목록과 합친다. 삭제된 글은 목록에 없어 post 가 undefined
async function fetchMyParticipations() {
    const mine = await api('/api/participations/me');
    if (!mine.length) return [];
    const posts = new Map((await fetchPosts()).map(p => [p.postId, p]));
    return mine.map(m => ({ ...m, post: posts.get(m.postId) }));
}

// 태그 선택 칩 (관심사 INTEREST 최대 5, 매력 CHARM 최대 3). 선택된 tagId 배열을 돌려주는 함수를 반환.
async function tagPicker(container, type, max, selectedIds = []) {
    const tags = await api(`/api/tags?type=${type}`);
    const boxes = tags.map(t => {
        const label = el('label', 'tag-check');
        const cb = el('input');
        cb.type = 'checkbox';
        cb.value = t.tagId;
        cb.checked = selectedIds.includes(t.tagId);
        label.append(cb, el('span', null, t.name));
        return label;
    });
    container.replaceChildren(...boxes);
    container.onchange = (e) => {
        const checked = container.querySelectorAll('input:checked');
        if (checked.length > max) {
            e.target.checked = false;
            alert(`최대 ${max}개까지 선택할 수 있어요.`);
        }
    };
    return () => [...container.querySelectorAll('input:checked')].map(cb => Number(cb.value));
}

// 프로필 본문 (내 프로필·타 회원 프로필 공용). extra: 닉네임 아래에 붙일 노드(팔로우 버튼 등)
// extra: 팔로우 수 아래 버튼 영역, opts.menu: 닉네임 줄 오른쪽(⋯ 메뉴 등), opts.age: 닉네임 옆 나이
function profileView(p, extra, opts = {}) {
    const tagList = (tags) => {
        const box = el('div', 'tags');
        if (!tags?.length) box.append(el('span', 'muted', '아직 선택하지 않았어요.'));
        else box.append(...tags.map(t => el('span', 'pf-tag', t.name)));
        return box;
    };
    const nameRow = el('div', 'pf-name-row');
    const name = el('span', 'pf-nickname', p.nickname);
    if (opts.age != null) name.append(el('span', 'pf-age', `${opts.age}세`));
    nameRow.append(name);
    if (opts.menu) nameRow.append(opts.menu);
    const follow = el('p', 'pf-follow');
    for (const [label, count, path] of [['팔로워', p.followerCount, 'followers'], ['팔로잉', p.followingCount, 'followings']]) {
        const b = el('button', null, label + ' ');
        b.type = 'button';
        b.append(el('b', null, count));
        b.onclick = () => openFollowList(p.memberId, label, path);
        follow.append(b);
    }
    const info = el('div', 'pf-info');
    info.append(nameRow, follow);
    if (extra) info.append(extra);
    if (p.hostRatingCnt > 0) {
        const rating = el('p', 'pf-rating', '주선자 평점 ');
        rating.append(el('b', null, `★ ${p.hostRatingAvg.toFixed(1)}`), ` 평가 ${p.hostRatingCnt}개`);
        info.append(rating);
    }

    // 사진: 대표 1 + 작은 4칸 (사진 API가 없어 자리만)
    const photos = el('div', 'pf-photos');
    const thumbs = el('div', 'pf-thumbs');
    for (let i = 0; i < 4; i++) thumbs.append(el('div', 'pf-thumb'));
    photos.append(el('div', 'pf-photo', '대표 사진'), thumbs);

    const top = el('div', 'pf-top');
    top.append(photos, info);

    const interests = el('div');
    interests.append(el('h3', 'pf-h', '관심사'), tagList(p.interests));
    const charms = el('div');
    charms.append(el('h3', 'pf-h', '나의 매력'), tagList(p.charms));
    const tagsRow = el('div', 'grid2 pf-tags-row');
    tagsRow.append(interests, charms);

    const root = el('div');
    root.append(top, el('h3', 'pf-h', '자기소개'), ...introBlocks(p.introduction), tagsRow);
    return root;
}

// 팔로워·팔로잉 목록 창. path: followers | followings
async function openFollowList(memberId, label, path) {
    let members;
    try {
        members = await api(`/api/follows/${memberId}/${path}`);
    } catch (e) {
        alert(e.message);
        return;
    }
    const dialog = el('dialog', 'follow-dialog');
    const title = el('h2', null, `${label} ${members.length}`);
    title.id = 'followTitle';
    dialog.setAttribute('aria-labelledby', title.id);
    const list = el('ul');
    list.append(...members.map(m => {
        const li = el('li');
        const link = el('a', null, m.nickname);
        link.href = `/profiles/${m.memberId}`;   // 본인이면 서버가 /mypage 로 보낸다
        li.append(el('div', 'avatar'), link);
        return li;
    }));
    if (!members.length) list.append(el('li', 'muted', label === '팔로워' ? '아직 팔로워가 없어요.' : '아직 팔로잉한 회원이 없어요.'));
    const close = el('button', 'btn', '닫기');
    close.type = 'button';
    close.onclick = () => dialog.close();
    dialog.append(title, list, close);
    dialog.onclick = (e) => { if (e.target === dialog) dialog.close(); };   // 바깥(backdrop)을 누르면 닫기
    dialog.onclose = () => dialog.remove();
    document.body.append(dialog);
    dialog.showModal();
}

// 자기소개는 "질문\n답\n\n질문\n답" 형태로 저장된다(회원가입 질문형 자기소개).
// 빈 줄로 나눈 덩어리마다 첫 줄이 ?로 끝나면 질문 라벨로, 아니면 본문만 보여 준다.
function introBlocks(text) {
    if (!text?.trim()) return [el('div', 'pf-intro', '아직 자기소개가 없어요.')];
    return text.trim().split(/\n\s*\n/).map(chunk => {
        const box = el('div', 'pf-intro');
        const [first, ...rest] = chunk.split('\n');
        if (rest.length && first.trim().endsWith('?')) {
            box.append(el('p', 'pf-q', first.trim()), el('p', 'pf-a', rest.join('\n')));
        } else {
            box.append(el('p', 'pf-a', chunk));
        }
        return box;
    });
}

// ── 질문형 자기소개 (회원가입·프로필 수정 공용)
const INTRO_QUESTIONS = ['주말엔 주로 무엇을 하며 보내세요?', '어떤 만남을 기대하고 있나요?'];

// 답 배열 → 저장 문자열 ("질문\n답\n\n질문\n답")
const joinIntro = (answers) => INTRO_QUESTIONS.map((q, i) => `${q}\n${answers[i].trim()}`).join('\n\n');

// 저장 문자열 → 답 배열. 질문 형식이 아닌 예전 자기소개는 첫 번째 답으로 넣는다.
function splitIntro(text) {
    const answers = INTRO_QUESTIONS.map(() => '');
    if (!text?.trim()) return answers;
    let matched = false;
    for (const chunk of text.trim().split(/\n\s*\n/)) {
        const [first, ...rest] = chunk.split('\n');
        const i = INTRO_QUESTIONS.indexOf(first.trim());
        if (i >= 0) { answers[i] = rest.join('\n'); matched = true; }
    }
    if (!matched) answers[0] = text.trim();
    return answers;
}

// ── 프로필 사진 편집 6칸 (첫 칸이 대표). 업로드 API가 없어 미리보기만 하고 서버로 보내지 않는다.
// 반환: { count() } — onChange 는 사진 수가 바뀔 때마다 호출
function photoEditor(grid, msgEl, onChange = () => {}) {
    const MAX = 6, MAX_BYTES = 5 * 1024 * 1024;
    const photos = [];   // { url }
    const input = el('input');
    input.type = 'file';
    input.accept = 'image/jpeg,image/png,image/webp';
    input.hidden = true;
    let replaceAt = -1;   // 교체 중인 칸 번호, -1 이면 추가

    input.onchange = () => {
        msgEl.textContent = '';
        for (const file of input.files) {
            if (!/^image\/(jpeg|png|webp)$/.test(file.type)) { msgEl.textContent = 'JPG, PNG, WEBP 이미지만 올릴 수 있어요.'; continue; }
            if (file.size > MAX_BYTES) { msgEl.textContent = '사진 한 장은 5MB 이하만 올릴 수 있어요.'; continue; }
            const ph = { url: URL.createObjectURL(file) };
            if (replaceAt >= 0) { URL.revokeObjectURL(photos[replaceAt].url); photos[replaceAt] = ph; break; }
            if (photos.length >= MAX) { msgEl.textContent = '사진은 최대 6장까지 올릴 수 있어요.'; break; }
            photos.push(ph);
        }
        input.value = '';
        render();
    };
    const pick = (at) => { replaceAt = at; input.multiple = at < 0; input.click(); };

    function render() {
        grid.replaceChildren(input);
        for (let i = 0; i < MAX; i++) {
            const slot = el('div', 'photo' + (i === 0 ? ' main' : ''));
            const ph = photos[i];
            if (ph) {
                const img = el('img');
                img.src = ph.url;
                img.alt = i === 0 ? '대표 사진' : `프로필 사진 ${i + 1}`;
                const ops = el('div', 'photo-ops');
                const change = el('button', null, '교체');
                change.type = 'button';
                change.onclick = () => pick(i);
                const remove = el('button', null, '삭제');
                remove.type = 'button';
                remove.onclick = () => { URL.revokeObjectURL(ph.url); photos.splice(i, 1); render(); };
                ops.append(change, remove);
                slot.append(img, ops);
            } else if (i === photos.length) {
                const add = el('button', 'photo-add', i === 0 ? '📷 대표 사진' : '+');
                add.type = 'button';
                add.setAttribute('aria-label', '사진 추가');
                add.onclick = () => pick(-1);
                slot.append(add);
            }
            if (i === 0) slot.append(el('span', 'badge', '대표'));
            grid.append(slot);
        }
        onChange(photos.length);
    }
    render();
    return { count: () => photos.length };
}
