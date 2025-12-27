<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="pageTitle" value="预约详情"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/admin_nav.jsp" %>

<div class="container py-4" style="max-width: 980px;">
  <div class="card">
    <div class="card-body">
      <div class="d-flex justify-content-between align-items-center">
        <h4 class="mb-0">预约详情 #${reservation.id}</h4>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/reservation?action=list&status=${reservation.status}">返回</a>
      </div>
      <hr>
      <div class="row g-3">
        <div class="col-md-6">
          <div class="fw-semibold">申请人</div>
          <div class="text-muted"><c:out value="${reservation.userRealName}"/>（${reservation.username}）</div>
        </div>
        <div class="col-md-6">
          <div class="fw-semibold">设备</div>
          <div class="text-muted"><c:out value="${reservation.deviceName}"/>（<c:out value="${reservation.deviceCategory}"/>）</div>
        </div>
        <div class="col-md-6">
          <div class="fw-semibold">预约时间</div>
          <div class="text-muted">
            <fmt:formatDate value="${reservation.startTime}" pattern="yyyy-MM-dd HH:mm"/> ~
            <fmt:formatDate value="${reservation.endTime}" pattern="yyyy-MM-dd HH:mm"/>
          </div>
        </div>
        <div class="col-md-6">
          <div class="fw-semibold">状态</div>
          <div><span class="badge text-bg-light">${reservation.status}</span></div>
        </div>
        <div class="col-12">
          <div class="fw-semibold">用途说明</div>
          <div class="text-muted"><c:out value="${reservation.purpose}"/></div>
        </div>
      </div>

      <hr>
      <h6 class="mb-2">审批信息</h6>
      <c:choose>
        <c:when test="${not empty reservation.approveResult}">
          <div class="alert alert-secondary mb-0">
            结果：${reservation.approveResult} ｜ 管理员：<c:out value="${reservation.approveAdminName}"/> ｜ 时间：
            <fmt:formatDate value="${reservation.approveTime}" pattern="yyyy-MM-dd HH:mm:ss"/>
            <div class="mt-2">意见：<c:out value="${reservation.approveComment}"/></div>
          </div>
        </c:when>
        <c:otherwise>
          <div class="text-muted">暂无审批记录</div>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>

