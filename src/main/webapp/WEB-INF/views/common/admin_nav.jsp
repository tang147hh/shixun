<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="uri" value="${pageContext.request.requestURI}"/>
<c:set var="isAdminDevice" value="${fn:contains(uri,'/admin/device')}"/>
<c:set var="isAdminRes" value="${fn:contains(uri,'/admin/reservation')}"/>
<c:set var="isAdminUser" value="${fn:contains(uri,'/admin/user')}"/>
<c:set var="isAdminUsage" value="${fn:contains(uri,'/admin/usage')}"/>
<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
  <div class="container">
    <a class="navbar-brand" href="${pageContext.request.contextPath}/admin/reservation?action=list&status=PENDING">后台管理</a>
    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navAdmin">
      <span class="navbar-toggler-icon"></span>
    </button>
    <div class="collapse navbar-collapse" id="navAdmin">
      <ul class="navbar-nav me-auto">
        <li class="nav-item"><a class="nav-link <c:if test='${isAdminDevice}'>active</c:if>" href="${pageContext.request.contextPath}/admin/device?action=list">设备管理</a></li>
        <li class="nav-item"><a class="nav-link <c:if test='${isAdminRes}'>active</c:if>" href="${pageContext.request.contextPath}/admin/reservation?action=list&status=PENDING">预约审批</a></li>
        <li class="nav-item"><a class="nav-link <c:if test='${isAdminUser}'>active</c:if>" href="${pageContext.request.contextPath}/admin/user?action=list">用户管理</a></li>
        <li class="nav-item"><a class="nav-link <c:if test='${isAdminUsage}'>active</c:if>" href="${pageContext.request.contextPath}/admin/usage?action=list">使用记录</a></li>
      </ul>
      <div class="d-flex align-items-center text-white small">
        <span class="me-3">管理员：<c:out value="${sessionScope.loginUser.realName}"/></span>
        <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/user?action=logout">退出</a>
      </div>
    </div>
  </div>
</nav>
