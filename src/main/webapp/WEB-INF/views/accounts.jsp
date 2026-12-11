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
</main>
</body>
</html>
