<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="pageTitle" value="登录 - 实验室设备预约系统"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="container py-5" style="max-width: 520px;">
  <div class="card shadow-sm">
    <div class="card-body p-4">
      <h4 class="mb-3">用户登录</h4>
      <c:if test="${not empty param.registered}">
        <div class="alert alert-success">注册成功，请登录。</div>
      </c:if>
      <c:if test="${not empty msg}">
        <div class="alert alert-danger"><c:out value="${msg}"/></div>
      </c:if>

      <form method="post" action="${pageContext.request.contextPath}/user" onsubmit="trimValue('username');">
        <input type="hidden" name="action" value="login"/>
        <div class="mb-3">
          <label class="form-label">用户名</label>
          <input id="username" name="username" class="form-control" required value="${param.username}">
        </div>
        <div class="mb-3">
          <label class="form-label">密码</label>
          <input type="password" name="password" class="form-control" required>
        </div>
        <button class="btn btn-primary w-100" type="submit">登录</button>
      </form>

      <div class="mt-3 small">
        没有账号？<a href="${pageContext.request.contextPath}/register.jsp">去注册</a>
      </div>
      <div class="mt-2 small text-muted">
        演示账号：admin/admin123（管理员），alice/123456，bob/123456
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>

