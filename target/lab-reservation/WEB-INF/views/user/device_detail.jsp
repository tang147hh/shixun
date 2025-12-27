<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="pageTitle" value="设备详情"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/user_nav.jsp" %>

<div class="container py-4" style="max-width: 900px;">
  <div class="card">
    <div class="card-body">
      <div class="d-flex justify-content-between align-items-start">
        <div>
          <h4 class="mb-1"><c:out value="${device.name}"/></h4>
          <div class="text-muted">类别：<c:out value="${device.category}"/> ｜ 型号：<c:out value="${device.model}"/></div>
          <div class="text-muted">位置：<c:out value="${device.location}"/></div>
        </div>
        <div class="text-end">
          <c:choose>
            <c:when test="${device.status=='AVAILABLE'}"><span class="badge text-bg-success">空闲</span></c:when>
            <c:when test="${device.status=='RESERVED'}"><span class="badge text-bg-warning">已预约</span></c:when>
            <c:when test="${device.status=='IN_USE'}"><span class="badge text-bg-primary">使用中</span></c:when>
            <c:when test="${device.status=='MAINTENANCE'}"><span class="badge text-bg-secondary">维修</span></c:when>
            <c:otherwise><span class="badge text-bg-dark">报废</span></c:otherwise>
          </c:choose>
        </div>
      </div>

      <hr>
      <div class="mb-3">
        <div class="fw-semibold mb-1">描述</div>
        <div class="text-muted"><c:out value="${device.description}"/></div>
      </div>

      <div class="alert alert-info mb-3">
        预约规则：同一设备同一时间段不可重复预约；用户同时进行中的预约最多 3 条。
      </div>

      <div class="text-muted small mb-3">
        可借用时间：不限制时长（仅需开始时间早于结束时间）。
      </div>

      <div class="d-flex gap-2">
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/device?action=list">返回列表</a>
        <a class="btn btn-success <c:if test='${device.status!="AVAILABLE"}'>disabled</c:if>"
           href="${pageContext.request.contextPath}/reservation?action=createPage&deviceId=${device.id}">发起预约</a>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
