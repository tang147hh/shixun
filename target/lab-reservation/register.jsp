<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="pageTitle" value="注册 - 实验室设备预约系统"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="container py-5" style="max-width: 620px;">
  <div class="card shadow-sm">
    <div class="card-body p-4">
      <h4 class="mb-3">用户注册</h4>
      <c:if test="${not empty msg}">
        <div class="alert alert-danger"><c:out value="${msg}"/></div>
      </c:if>
      <form method="post" action="${pageContext.request.contextPath}/user" id="regForm">
        <input type="hidden" name="action" value="register"/>
        <div class="row">
          <div class="col-md-6 mb-3">
            <label class="form-label">用户名</label>
            <input name="username" class="form-control" required minlength="3" value="${param.username}">
            <div class="form-text">至少3位</div>
          </div>
          <div class="col-md-6 mb-3">
            <label class="form-label">密码</label>
            <input type="password" name="password" class="form-control" required minlength="6">
            <div class="form-text">至少6位</div>
          </div>
        </div>
        <div class="row">
          <div class="col-md-6 mb-3">
            <label class="form-label">姓名</label>
            <input name="realName" class="form-control" value="${param.realName}">
          </div>
          <div class="col-md-6 mb-3">
            <label class="form-label">手机号</label>
            <input name="phone" class="form-control" value="${param.phone}">
          </div>
        </div>
        <button class="btn btn-success w-100" type="submit">注册</button>
      </form>

      <div class="mt-3 small">
        已有账号？<a href="${pageContext.request.contextPath}/login.jsp">去登录</a>
      </div>
    </div>
  </div>
</div>

<script>
  document.getElementById('regForm').addEventListener('submit', function(e) {
    var pwd = this.querySelector('input[name="password"]').value || '';
    if (pwd.trim().length < 6) {
      e.preventDefault();
      alert('密码至少6位');
    }
  });
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>

