<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% pageContext.setAttribute("dtf", DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm")); %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${account.name()}"/></title>
    <link rel="stylesheet" href="${ctx}/css/app.css">
</head>
<body>
<main class="container">
    <a class="back" href="${ctx}/accounts" aria-label="계좌 목록으로">‹</a>

    <section class="card">
        <p class="label"><c:out value="${account.name()}"/></p>
        <p class="big-amount">${String.format('%,d', account.balance())}원</p>

        <button class="btn btn-secondary" type="button" data-open="edit-sheet">계좌 정보 수정</button>
    </section>

    <section class="card">
        <div class="section-head">
            <h2 class="section-title">결제 내역</h2>
            <button class="text-btn" type="button" data-open="history-sheet">추가</button>
        </div>
        <c:choose>
            <c:when test="${empty histories}">
                <p class="empty">결제 내역이 없어요</p>
            </c:when>
            <c:otherwise>
                <ul class="list">
                    <c:forEach var="h" items="${histories}">
                        <c:set var="title" value="${empty h.memo() ? '결제' : h.memo()}"/>
                        <c:set var="amount" value="${String.format('%,d', h.amount())}"/>
                        <li class="row">
                            <span class="row-main">
                                <span class="row-title"><c:out value="${title}"/></span>
                                <span class="row-sub">${h.createdAt().format(dtf)}</span>
                            </span>
                            <span class="row-amount">${amount}원</span>
                            <form class="row-action" action="${ctx}/accounts/${account.id()}/histories/${h.id()}" data-method="DELETE"
                                  data-confirm="'<c:out value='${title}'/>' ${amount}원 내역을 삭제할까요?">
                                <button class="icon-btn icon-btn-sm" type="submit" aria-label="<c:out value='${title}'/> 내역 삭제">✕</button>
                            </form>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>

    <%-- 서버가 결제 내역까지 함께 지우므로, 내역이 있으면 확인 창에서 건수를 알려준다 --%>
    <c:set var="historyNotice" value="${empty histories ? '' : ' 결제 내역 ' += histories.size() += '건도 함께 삭제돼요.'}"/>
    <form class="danger-zone" action="${ctx}/accounts?id=${account.id()}" data-method="DELETE"
          data-confirm="'<c:out value='${account.name()}'/>' 계좌를 삭제할까요?${historyNotice} 되돌릴 수 없어요."
          data-redirect="${ctx}/accounts">
        <p class="form-error" role="alert"></p>
        <button class="btn btn-danger-text" type="submit">계좌 삭제</button>
    </form>
</main>

<dialog class="sheet" id="edit-sheet" aria-labelledby="edit-sheet-title">
    <form class="form sheet-body" action="${ctx}/accounts?id=${account.id()}" data-method="PUT">
        <header class="sheet-header">
            <h2 class="sheet-title" id="edit-sheet-title">계좌 정보 수정</h2>
            <button class="icon-btn" type="button" data-close aria-label="닫기">✕</button>
        </header>

        <label class="field">
            <span class="label">계좌 이름</span>
            <input class="input" name="name" maxlength="100" required value="<c:out value='${account.name()}'/>">
        </label>

        <div class="field amount-field">
            <label class="label" for="edit-balance">잔액</label>
            <div class="amount-box">
                <input class="amount-input" id="edit-balance" type="text" inputmode="numeric" autocomplete="off" placeholder="0"
                       value="${account.balance()}" autofocus>
                <span class="amount-unit">원</span>
            </div>
            <input type="hidden" name="balance" value="${account.balance()}">
            <p class="amount-hint" aria-live="polite"></p>
            <div class="chips">
                <button class="chip" type="button" data-add="10000">+1만</button>
                <button class="chip" type="button" data-add="50000">+5만</button>
                <button class="chip" type="button" data-add="100000">+10만</button>
                <button class="chip" type="button" data-add="1000000">+100만</button>
            </div>
        </div>

        <p class="form-error" role="alert"></p>
        <button class="btn btn-primary sheet-cta" type="submit">저장하기</button>
    </form>
</dialog>

<dialog class="sheet" id="history-sheet" aria-labelledby="history-sheet-title">
    <form class="form sheet-body" action="${ctx}/accounts/${account.id()}/histories" data-method="POST">
        <header class="sheet-header">
            <h2 class="sheet-title" id="history-sheet-title">결제 내역 추가</h2>
            <button class="icon-btn" type="button" data-close aria-label="닫기">✕</button>
        </header>

        <div class="field amount-field">
            <label class="label" for="history-amount">금액</label>
            <div class="amount-box">
                <%-- name 없는 보이는 칸에 required → 빈 금액이면 브라우저가 제출을 막는다 --%>
                <input class="amount-input" id="history-amount" type="text" inputmode="numeric" autocomplete="off" placeholder="0"
                       required autofocus>
                <span class="amount-unit">원</span>
            </div>
            <input type="hidden" name="amount" value="0">
            <p class="amount-hint" aria-live="polite"></p>
            <div class="chips">
                <button class="chip" type="button" data-add="1000">+1천</button>
                <button class="chip" type="button" data-add="5000">+5천</button>
                <button class="chip" type="button" data-add="10000">+1만</button>
                <button class="chip" type="button" data-add="50000">+5만</button>
            </div>
        </div>

        <label class="field">
            <span class="label">메모</span>
            <input class="input" name="memo" maxlength="255" placeholder="예: 점심 식사">
        </label>

        <p class="form-error" role="alert"></p>
        <button class="btn btn-primary sheet-cta" type="submit">추가하기</button>
    </form>
</dialog>

<script src="${ctx}/js/form.js" defer></script>
<script src="${ctx}/js/amount.js" defer></script>
<script src="${ctx}/js/sheet.js" defer></script>
</body>
</html>
