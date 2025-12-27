<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="pageTitle" value="预约审批"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/admin_nav.jsp" %>

<div class="container py-4">
  <div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="mb-0">预约审批</h4>
  </div>

  <c:if test="${not empty msg}">
    <div class="alert alert-danger"><c:out value="${msg}"/></div>
  </c:if>

  <ul class="nav nav-pills mb-3">
    <li class="nav-item"><a class="nav-link <c:if test='${status=="PENDING"}'>active</c:if>" href="${pageContext.request.contextPath}/admin/reservation?action=list&status=PENDING">待审批</a></li>
    <li class="nav-item"><a class="nav-link <c:if test='${status=="APPROVED"}'>active</c:if>" href="${pageContext.request.contextPath}/admin/reservation?action=list&status=APPROVED">已通过</a></li>
    <li class="nav-item"><a class="nav-link <c:if test='${status=="REJECTED"}'>active</c:if>" href="${pageContext.request.contextPath}/admin/reservation?action=list&status=REJECTED">已驳回</a></li>
    <li class="nav-item"><a class="nav-link <c:if test='${status=="CANCELED"}'>active</c:if>" href="${pageContext.request.contextPath}/admin/reservation?action=list&status=CANCELED">已取消</a></li>
    <li class="nav-item"><a class="nav-link <c:if test='${status=="IN_USE"}'>active</c:if>" href="${pageContext.request.contextPath}/admin/reservation?action=list&status=IN_USE">使用中</a></li>
    <li class="nav-item"><a class="nav-link <c:if test='${status=="FINISHED"}'>active</c:if>" href="${pageContext.request.contextPath}/admin/reservation?action=list&status=FINISHED">已完成</a></li>
  </ul>

  <div class="card">
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead class="table-light">
        <tr>
          <th>ID</th>
          <th>申请人</th>
          <th>设备</th>
          <th>时间</th>
          <th>用途</th>
          <th>状态</th>
          <th style="width: 220px;">操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.data}" var="r">
          <tr>
            <td>${r.id}</td>
            <td><c:out value="${r.userRealName}"/>（${r.username}）</td>
            <td><c:out value="${r.deviceName}"/></td>
            <td>
              <fmt:formatDate value="${r.startTime}" pattern="yyyy-MM-dd HH:mm"/> ~
              <fmt:formatDate value="${r.endTime}" pattern="HH:mm"/>
            </td>
            <td class="text-muted"><c:out value="${r.purpose}"/></td>
            <td><span class="badge text-bg-light">${r.status}</span></td>
            <td>
              <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/admin/reservation?action=detail&id=${r.id}">详情</a>
              <c:if test="${r.status=='PENDING'}">
                <button class="btn btn-sm btn-success" data-bs-toggle="modal" data-bs-target="#approveModal"
                        onclick="openApproveModal(${r.id}, 'APPROVED')">通过</button>
                <button class="btn btn-sm btn-danger" data-bs-toggle="modal" data-bs-target="#approveModal"
                        onclick="openApproveModal(${r.id}, 'REJECTED')">驳回</button>
              </c:if>
              <c:if test="${r.status!='PENDING'}">
                <span class="text-muted small">-</span>
              </c:if>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty page.data}">
          <tr><td colspan="7" class="text-center text-muted py-4">暂无数据</td></tr>
        </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <c:if test="${page.totalPages > 1}">
    <nav class="mt-3">
      <ul class="pagination">
        <li class="page-item <c:if test='${page.pageNo==1}'>disabled</c:if>">
          <a class="page-link" href="${pageContext.request.contextPath}/admin/reservation?action=list&status=${status}&pageNo=${page.pageNo-1}">上一页</a>
        </li>
        <c:forEach begin="1" end="${page.totalPages}" var="p">
          <li class="page-item <c:if test='${p==page.pageNo}'>active</c:if>">
            <a class="page-link" href="${pageContext.request.contextPath}/admin/reservation?action=list&status=${status}&pageNo=${p}">${p}</a>
          </li>
        </c:forEach>
        <li class="page-item <c:if test='${page.pageNo==page.totalPages}'>disabled</c:if>">
          <a class="page-link" href="${pageContext.request.contextPath}/admin/reservation?action=list&status=${status}&pageNo=${page.pageNo+1}">下一页</a>
        </li>
      </ul>
    </nav>
  </c:if>
</div>

<!-- 审批 Modal -->
<div class="modal fade" id="approveModal" tabindex="-1">
  <div class="modal-dialog">
    <form class="modal-content" method="post" action="${pageContext.request.contextPath}/admin/reservation">
      <input type="hidden" name="action" value="approve"/>
      <input type="hidden" name="reservationId" id="approveReservationId">
      <input type="hidden" name="result" id="approveResult">
      <div class="modal-header">
        <h5 class="modal-title">审批操作</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
      </div>
      <div class="modal-body">
        <div class="mb-2 text-muted small">预约ID：<span id="approveReservationIdText"></span></div>
        <div class="mb-3">
          <label class="form-label">审批意见</label>
          <textarea class="form-control" name="comment" rows="3" placeholder="可填写原因/注意事项"></textarea>
        </div>
      </div>
      <div class="modal-footer">
        <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">取消</button>
        <button class="btn btn-primary" type="submit">确认提交</button>
      </div>
    </form>
  </div>
</div>

<script>
  function openApproveModal(id, result) {
    document.getElementById('approveReservationId').value = id;
    document.getElementById('approveResult').value = result;
    document.getElementById('approveReservationIdText').innerText = id;
  }
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
