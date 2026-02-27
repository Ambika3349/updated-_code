<%
if(session.getAttribute("userId") == null){
    response.sendRedirect("login.jsp");
}
%>

<!DOCTYPE html>
<html>
<head>
<title>Home</title>
</head>
<body>
<h2>Welcome! Login Successful</h2>
<a href="LogoutServlet">Logout</a>
</body>
</html>