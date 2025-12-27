<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="uri" value="${pageContext.request.requestURI}"/>
<c:set var="isDevice" value="${fn:contains(uri,'/device')}"/>
<c:set var="isReservation" value="${fn:contains(uri,'/reservation')}"/>
<c:set var="isMyUsage" value="${isReservation and param.action=='myUsage'}"/>
<c:set var="isMyRes" value="${isReservation and (param.action==null or param.action!='myUsage')}"/>
<nav class="navbar navbar-expand-lg navbar-dark bg-primary">
  <div class="container">
    <a class="navbar-brand" href="${pageContext.request.contextPath}/device?action=list">实验室设备预约</a>
    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navUser">
      <span class="navbar-toggler-icon"></span>
    </button>
    <div class="collapse navbar-collapse" id="navUser">
      <ul class="navbar-nav me-auto">
        <li class="nav-item"><a class="nav-link <c:if test='${isDevice}'>active</c:if>" href="${pageContext.request.contextPath}/device?action=list">设备列表</a></li>
        <li class="nav-item"><a class="nav-link <c:if test='${isMyRes}'>active</c:if>" href="${pageContext.request.contextPath}/reservation?action=myList">我的预约</a></li>
        <li class="nav-item"><a class="nav-link <c:if test='${isMyUsage}'>active</c:if>" href="${pageContext.request.contextPath}/reservation?action=myUsage">使用记录</a></li>
      </ul>
      <div class="d-flex align-items-center text-white small">
        <span class="me-3">当前用户：<c:out value="${sessionScope.loginUser.realName}"/></span>
        <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/user?action=logout">退出</a>
      </div>
    </div>
  </div>
</nav>
