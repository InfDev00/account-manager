// [data-open="시트 id"] 버튼 → <dialog class="sheet"> 를 연다.
// ESC 닫기·포커스 가두기는 <dialog> 가 해주고, ✕ 버튼([data-close])과 바깥(backdrop) 클릭만 여기서 처리한다.
document.querySelectorAll('[data-open]').forEach(btn => {
    const sheet = document.getElementById(btn.dataset.open);
    btn.addEventListener('click', () => sheet.showModal());
    sheet.querySelector('[data-close]').addEventListener('click', () => sheet.close());
    sheet.addEventListener('click', e => { if (e.target === sheet) sheet.close(); });
});
