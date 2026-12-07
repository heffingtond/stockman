<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>

<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>

<html>
<head>
<meta charset="UTF-8">

<style type="text/css" media="all">
@import "/stockman/css/navbar.css";
@import "/stockman/css/pageFormat.css";
@import "/stockman/css/header.css";
</style>

<title>Stock Man Login</title>
<link rel="icon" type="image/x-icon" href="/stockman/images/moneyman.png">

</head>
<body>

	<%@ include file="header.jsp" %>

	<div id="content">
		<div id="inputField">
		    <div style="text-align: center;">
		        <h1>User Login</h1>
				<div id="errors">
			       	<c:if test="${fn:length(sessionScope.UserBean.errors) > 0}">
		     			<c:forEach var="error" items="${sessionScope.UserBean.errors}">
		         			<c:out value="${error}"/><br/><br/>
		     			</c:forEach>
	   					${sessionScope.UserBean.clearErrors}
			       	</c:if>
			    </div>  
				<p>
	            ${requestScope.userMessage}<br><br>
	            
	            </p>
		        <form action="/stockman/StockManServlet" method="post">
		            <label for="username">Username:</label>
		            <input type="text" id="username" name="username"><br><br>
		            <label for="password">Password:</label>
		            <input type="password" id="password" name="password"><br><br>
		            <input type="submit" value="Login" name="LoginAction">
		            <br />
		            <br />
		            <a href="/stockman/StockManServlet?LoginAction=forgotUserId">Forgot Username</a>
		            &nbsp;
		            <a href="/stockman/StockManServlet?LoginAction=forgotPassword">Forgot Password</a>
		        </form>
		    </div>
	    </div>
	</div>    	    
</body>
</html>