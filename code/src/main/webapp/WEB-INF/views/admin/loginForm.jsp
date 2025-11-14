<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:url value="/" var="CONTEXT_PATH" />

<!DOCTYPE html>
<html>
<head>
<title>관리자 로그인</title>
<link href="${CONTEXT_PATH}css/login.css" rel="stylesheet"> </head>
<body>
    <div class="container">
        <form class="form-signin" name="loginForm" 
              action="<c:url value='/admin/loginAction.do'/>" method="POST">
            
            <h2 class="form-signin-heading">관리자 로그인</h2>
            
            <c:if test="${!empty message}">
                <div style="color: red; margin-bottom: 10px;">
                    ${message}
                </div>
            </c:if>
            
            <label for="MEMBER_ID">ID</label>
            <input type="text" id="MEMBER_ID" name="MEMBER_ID" class="form-control" required autofocus>
            
            <label for="MEMBER_PASSWD">Password</label>
            <input type="password" id="MEMBER_PASSWD" name="MEMBER_PASSWD" class="form-control" required>
            
            <button type="submit">로그인</button>
        </form>
    </div> 
</body>
</html>