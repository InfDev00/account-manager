// .amount-field 금액 입력칸
//   - 보이는 칸은 "11,000" 처럼 콤마로 표시하고, 서버에는 hidden input 으로 숫자만 보낸다
//   - 1만원 이상이면 아래에 "1만1천원" 처럼 읽어준다
//   - data-add 버튼은 그 금액만큼 더한다
const MAX_DIGITS = 15;   // JS Number 가 정확히 표현하는 범위(2^53) 안쪽
const UNITS = ['', '만', '억', '조'];

// 11000 → "1만1천원", 150000000 → "1억5천만원"
function toKoreanAmount(n) {
    const parts = [];
    for (let i = 0; n > 0; i++, n = Math.floor(n / 10000)) {
        const group = n % 10000;
        if (!group) continue;
        const thousands = Math.floor(group / 1000), rest = group % 1000;
        parts.unshift((thousands ? thousands + '천' : '') + (rest || '') + UNITS[i]);
    }
    return parts.join('') + '원';
}

document.querySelectorAll('.amount-field').forEach(field => {
    const input = field.querySelector('.amount-input');
    const hidden = field.querySelector('input[type=hidden]');
    const hint = field.querySelector('.amount-hint');

    const read = () => Number(input.value.replace(/\D/g, '').slice(0, MAX_DIGITS));
    const render = n => {
        // ponytail: 다시 그리면 커서가 끝으로 간다. 중간 수정이 잦아지면 커서 위치 보정 추가
        input.value = n ? n.toLocaleString('ko-KR') : '';
        hidden.value = n;
        hint.textContent = n >= 10000 ? toKoreanAmount(n) : '';
    };

    input.addEventListener('input', () => render(read()));
    field.querySelectorAll('[data-add]').forEach(btn => btn.addEventListener('click', () => {
        render(Math.min(read() + Number(btn.dataset.add), 10 ** MAX_DIGITS - 1));
        input.focus();
    }));
    render(read());   // value 가 미리 채워진 경우(수정 화면 등)
});
