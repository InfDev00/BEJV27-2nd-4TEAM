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
    if (!res.ok) throw new Error(json?.message ?? '요청에 실패했습니다.');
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

function timeAgo(iso) {
    const sec = (Date.now() - new Date(iso)) / 1000;
    if (sec < 60) return '방금 전';
    if (sec < 3600) return `${Math.floor(sec / 60)}분 전`;
    if (sec < 86400) return `${Math.floor(sec / 3600)}시간 전`;
    return `${Math.floor(sec / 86400)}일 전`;
}

const MATCH_TYPE = { MEETING: '미팅', BLIND_DATE: '소개팅' };
const POST_STATUS = { RECRUITING: '모집 중', CLOSED: '모집 마감', CANCELLED: '모집 취소' };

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
function profileView(p, extra) {
    const tagList = (tags) => {
        const box = el('div', 'tags');
        if (!tags?.length) box.append(el('span', 'muted', '아직 선택하지 않았어요.'));
        else box.append(...tags.map(t => el('span', 'pill', t.name)));
        return box;
    };
    const follow = el('p', 'pf-follow');
    follow.append('팔로워 ', el('b', null, p.followerCount), '팔로잉 ', el('b', null, p.followingCount));
    const info = el('div');
    info.append(el('p', 'pf-nickname', p.nickname), follow);
    if (extra) info.append(extra);

    const top = el('div', 'pf-top');
    top.append(el('div', 'pf-photo', '대표 사진'), info);

    const interests = el('div');
    interests.append(el('h3', 'pf-h', '관심사'), tagList(p.interests));
    const charms = el('div');
    charms.append(el('h3', 'pf-h', '나의 매력'), tagList(p.charms));
    const tagsRow = el('div', 'grid2');
    tagsRow.append(interests, charms);

    const root = el('div');
    root.append(top, el('h3', 'pf-h', '자기소개'), el('div', 'pf-intro', p.introduction || '아직 자기소개가 없어요.'), tagsRow);
    return root;
}
