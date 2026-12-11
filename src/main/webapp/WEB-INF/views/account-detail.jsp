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
    </section>

    <section class="card">
        <h2 class="section-title">결제 내역</h2>
        <c:choose>
            <c:when test="${empty histories}">
                <p class="empty">결제 내역이 없어요</p>
            </c:when>
            <c:otherwise>
                <ul class="list">
                    <c:forEach var="h" items="${histories}">
                        <li class="row">
                            <span class="row-main">
                                <span class="row-title"><c:out value="${empty h.memo() ? '결제' : h.memo()}"/></span>
                                <span class="row-sub">${h.createdAt().format(dtf)}</span>
                            </span>
                            <span class="row-amount">${String.format('%,d', h.amount())}원</span>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
