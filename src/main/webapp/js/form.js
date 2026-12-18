// data-method 가 붙은 form 을 fetch 로 전송한다.
// HTML form 은 GET/POST 만 보낼 수 있어서 PUT/DELETE 는 JS 가 필요하다.
// body 는 URLSearchParams → application/x-www-form-urlencoded (서버 readBody() 형식과 동일)
//
// 선택 속성
//   data-confirm="..."   전송 전에 확인 창을 띄운다
//   data-redirect="..."  성공 시 이동할 주소 (없으면 현재 페이지 새로고침)
const ERROR_MESSAGES = {
    400: '입력값을 확인해 주세요',
    404: '계좌를 찾을 수 없어요',
};

document.querySelectorAll('form[data-method]').forEach(form => {
    form.addEventListener('submit', async e => {
        e.preventDefault();
        if (form.dataset.confirm && !confirm(form.dataset.confirm)) return;

        // .form-error 칸이 없는 작은 폼(내역 행 삭제 등)은 alert 로 알린다
        const error = form.querySelector('.form-error');
        const showError = msg => error ? (error.textContent = msg) : alert(msg);
        const button = form.querySelector('button[type=submit]');
        if (error) error.textContent = '';
        button.disabled = true;

        try {
            const res = await fetch(form.action, {
                method: form.dataset.method,
                body: new URLSearchParams(new FormData(form)),
            });
            if (res.ok) {
                if (form.dataset.redirect) location.href = form.dataset.redirect;
                else location.reload();
                return;
            }
            showError(ERROR_MESSAGES[res.status] ?? '요청을 처리하지 못했어요');
        } catch {
            showError('서버에 연결할 수 없어요');
        }
        button.disabled = false;
    });
});
