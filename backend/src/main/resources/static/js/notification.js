// 헤더 알림 창. type="module" 이라 common.js 다음에 실행되고 변수도 페이지와 섞이지 않는다.
const PAGE_SIZE = 10;
const $ = (id) => document.getElementById(id);
const bell = $('noti-bell'), badge = $('noti-badge'), panel = $('noti-panel'), list = $('noti-list'), more = $('noti-more');
let size = PAGE_SIZE;

const urlOf = (n) => n.type === 'APPLY' ? `/posts/${n.targetId}/applicants` : `/posts/${n.targetId}`;

function item(n) {
    const a = el('a', 'noti-item', n.content);
    a.href = urlOf(n);
    a.append(el('time', null, timeAgo(n.createdAt)));
    a.onclick = async (e) => {
        e.preventDefault();
        toggle(false);   // 열린 채 떠나면 뒤로가기 때 브라우저 캐시(bfcache)가 열린 창을 그대로 복원한다
        // 읽음 처리에 실패해도 이동은 한다
        await api(`/api/notifications/read/${n.id}`, { method: 'PATCH' }).catch(() => {});
        location.href = a.href;
    };
    return a;
}

// 안 읽은 알림 목록과 배지를 함께 갱신한다.
// 새 알림·읽음 처리로 페이지 경계가 밀리므로 page 대신 size 를 늘려 항상 처음부터 조회한다.
async function load() {
    const { content, totalElements } = await api(`/api/notifications?size=${size}`);
    list.replaceChildren(...content.map(item));
    more.hidden = content.length >= totalElements;
    badge.textContent = totalElements > 99 ? '99+' : totalElements;
    badge.hidden = totalElements === 0;
}

function toggle(open) {
    panel.hidden = !open;
    bell.setAttribute('aria-expanded', open);
    if (!open) return;
    size = PAGE_SIZE;
    load().catch(e => alert(e.message));
}

bell.onclick = () => toggle(panel.hidden);
more.onclick = () => { size += PAGE_SIZE; load().catch(e => alert(e.message)); };
$('noti-read-all').onclick = () => api('/api/notifications/read', { method: 'PATCH' }).then(load).catch(e => alert(e.message));
document.addEventListener('click', (e) => { if (!panel.hidden && !e.target.closest('.noti')) toggle(false); });
document.addEventListener('keydown', (e) => { if (e.key === 'Escape' && !panel.hidden) { toggle(false); bell.focus(); } });

// 끊기면 브라우저가 자동 재연결한다. 연결될 때마다 다시 조회해 놓친 알림을 반영한다.
const source = new EventSource('/api/notifications/subscribe');
source.onopen = () => load().catch(() => {});
source.addEventListener('notification', () => load().catch(() => {}));
// 뒤로가기로 캐시에서 복원된 화면은 목록·배지가 떠날 때 상태라 다시 조회한다
window.addEventListener('pageshow', (e) => { if (e.persisted) load().catch(() => {}); });
