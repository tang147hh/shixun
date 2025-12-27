<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="pageTitle" value="错误 - 实验室设备预约系统"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<div class="container py-5" style="max-width: 720px;">
  <div class="alert alert-warning">
    <h5 class="mb-2">发生错误</h5>
    <c:choose>
      <c:when test="${param.msg == 'NO_PERMISSION'}">无权限访问该页面。</c:when>
      <c:otherwise>请求处理失败，请返回重试。</c:otherwise>
    </c:choose>
    <%
      Throwable ex = exception;
      if (ex == null) {
        Object obj = request.getAttribute("javax.servlet.error.exception");
        if (obj instanceof Throwable) ex = (Throwable) obj;
      }
      if (ex != null) {
    %>
      <hr>
      <div class="small text-muted">
        <div>异常类型：<%= ex.getClass().getName() %></div>
        <div>异常信息：<%= ex.getMessage() %></div>
      </div>
    <%
      }
    %>
  </div>
  <a class="btn btn-primary" href="${pageContext.request.contextPath}/index.jsp">返回首页</a>
</div>
<%@ include file="/WEB-INF/views/common/footer.jsp" %>
