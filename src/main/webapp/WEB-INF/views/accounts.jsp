<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="total" value="${0}"/>
<c:forEach var="a" items="${accounts}">
    <c:set var="total" value="${total + a.balance()}"/>
</c:forEach>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>내 계좌</title>
    <link rel="stylesheet" href="${ctx}/css/app.css">
</head>
<body>
<main class="container">
    <h1 class="page-title">내 계좌</h1>

    <section class="card">
        <p class="label">총 잔액</p>
        <p class="big-amount">${String.format('%,d', total)}원</p>
    </section>

    <section class="card">
        <h2 class="section-title">계좌 ${accounts.size()}개</h2>
        <c:choose>
            <c:when test="${empty accounts}">
                <p class="empty">등록된 계좌가 없어요</p>
            </c:when>
            <c:otherwise>
                <ul class="list">
                    <c:forEach var="a" items="${accounts}">
                        <li>
                            <a class="row" href="${ctx}/accounts/detail?id=${a.id()}">
                                <span class="avatar"><c:out value="${a.name().substring(0, 1)}"/></span>
                                <span class="row-main">
                                    <span class="row-title"><c:out value="${a.name()}"/></span>
                                </span>
                                <span class="row-amount">${String.format('%,d', a.balance())}원</span>
                                <span class="chevron">›</span>
                            </a>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>

    <button class="btn btn-secondary" type="button" data-open="add-sheet">계좌 추가</button>
</main>

<%-- 오른쪽에서 밀려 들어오는 시트. <dialog> 라서 ESC 닫기·포커스 가두기는 브라우저가 해준다 --%>
<dialog class="sheet" id="add-sheet" aria-labelledby="add-sheet-title">
    <form class="form sheet-body" action="${ctx}/accounts" data-method="POST">
        <header class="sheet-header">
            <h2 class="sheet-title" id="add-sheet-title">계좌 추가</h2>
            <button class="icon-btn" type="button" data-close aria-label="닫기">✕</button>
        </header>

        <label class="field">
            <span class="label">계좌 이름</span>
            <input class="input" name="name" maxlength="100" required placeholder="예: 생활비 통장" autofocus>
        </label>

        <div class="field amount-field">
            <label class="label" for="add-balance">잔액</label>
            <div class="amount-box">
                <input class="amount-input" id="add-balance" type="text" inputmode="numeric" autocomplete="off" placeholder="0">
                <span class="amount-unit">원</span>
            </div>
            <input type="hidden" name="balance" value="0">
            <p class="amount-hint" aria-live="polite"></p>
            <div class="chips">
                <button class="chip" type="button" data-add="10000">+1만</button>
                <button class="chip" type="button" data-add="50000">+5만</button>
                <button class="chip" type="button" data-add="100000">+10만</button>
                <button class="chip" type="button" data-add="1000000">+100만</button>
            </div>
        </div>

        <p class="form-error" role="alert"></p>
        <button class="btn btn-primary sheet-cta" type="submit">추가하기</button>
    </form>
</dialog>

<script src="${ctx}/js/form.js" defer></script>
<script src="${ctx}/js/amount.js" defer></script>
<script src="${ctx}/js/sheet.js" defer></script>
</body>
</html>
