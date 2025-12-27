<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="pageTitle" value="使用记录管理"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/admin_nav.jsp" %>

<div class="container py-4">
  <div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="mb-0">使用记录管理</h4>
  </div>

  <c:if test="${not empty msg}">
    <div class="alert alert-danger"><c:out value="${msg}"/></div>
  </c:if>

  <div class="card mb-4">
    <div class="card-body">
      <div class="fw-semibold mb-2">使用登记（按预约状态筛选）</div>
      <form class="row g-2" method="get" action="${pageContext.request.contextPath}/admin/usage">
        <input type="hidden" name="action" value="list"/>
        <div class="col-md-4">
          <select class="form-select" name="resStatus">
            <option value="APPROVED" <c:if test="${resStatus=='APPROVED'}">selected</c:if>>待登记使用（已通过）</option>
            <option value="IN_USE" <c:if test="${resStatus=='IN_USE'}">selected</c:if>>待登记归还（使用中）</option>
            <option value="FINISHED" <c:if test="${resStatus=='FINISHED'}">selected</c:if>>已完成</option>
          </select>
        </div>
        <div class="col-md-2 d-grid">
          <button class="btn btn-dark" type="submit">筛选</button>
        </div>
      </form>

      <div class="table-responsive mt-3">
        <table class="table table-sm table-hover align-middle mb-0">
          <thead class="table-light">
          <tr>
            <th>预约ID</th>
            <th>申请人</th>
            <th>设备</th>
            <th>时间</th>
            <th>状态</th>
            <th style="width: 180px;">操作</th>
          </tr>
          </thead>
          <tbody>
          <c:forEach items="${reservationPage.data}" var="r">
            <tr>
              <td>${r.id}</td>
              <td><c:out value="${r.userRealName}"/></td>
              <td><c:out value="${r.deviceName}"/></td>
              <td>
                <fmt:formatDate value="${r.startTime}" pattern="yyyy-MM-dd HH:mm"/> ~
                <fmt:formatDate value="${r.endTime}" pattern="HH:mm"/>
              </td>
              <td><span class="badge text-bg-light">${r.status}</span></td>
              <td>
                <c:if test="${r.status=='APPROVED'}">
                  <a class="btn btn-sm btn-success"
                     href="${pageContext.request.contextPath}/admin/usage?action=checkin&reservationId=${r.id}"
                     onclick="return confirmAction('确认登记使用？');">登记使用</a>
                </c:if>
                <c:if test="${r.status=='IN_USE'}">
                  <button class="btn btn-sm btn-primary" data-bs-toggle="modal" data-bs-target="#checkoutModal"
                          onclick="openCheckoutModal(${r.id});">登记归还</button>
                </c:if>
                <c:if test="${r.status!='APPROVED' && r.status!='IN_USE'}">-</c:if>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty reservationPage.data}">
            <tr><td colspan="6" class="text-center text-muted py-3">暂无数据</td></tr>
          </c:if>
          </tbody>
        </table>
      </div>
    </div>
  </div>

  <div class="card">
    <div class="card-body">
      <div class="fw-semibold mb-2">使用记录列表</div>
      <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
          <thead class="table-light">
          <tr>
            <th>预约ID</th>
            <th>用户</th>
            <th>设备</th>
            <th>签到</th>
            <th>归还</th>
            <th>备注</th>
          </tr>
          </thead>
          <tbody>
          <c:forEach items="${usagePage.data}" var="u">
            <tr>
              <td>${u.reservationId}</td>
              <td><c:out value="${u.userRealName}"/></td>
              <td><c:out value="${u.deviceName}"/></td>
              <td><fmt:formatDate value="${u.checkinTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
              <td><fmt:formatDate value="${u.checkoutTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
              <td class="text-muted"><c:out value="${u.conditionNote}"/></td>
            </tr>
          </c:forEach>
          <c:if test="${empty usagePage.data}">
            <tr><td colspan="6" class="text-center text-muted py-3">暂无数据</td></tr>
          </c:if>
          </tbody>
        </table>
      </div>

      <c:if test="${usagePage.totalPages > 1}">
        <nav class="mt-3">
          <ul class="pagination">
            <li class="page-item <c:if test='${usagePage.pageNo==1}'>disabled</c:if>">
              <a class="page-link" href="${pageContext.request.contextPath}/admin/usage?action=list&resStatus=${resStatus}&usagePageNo=${usagePage.pageNo-1}">上一页</a>
            </li>
            <c:forEach begin="1" end="${usagePage.totalPages}" var="p">
              <li class="page-item <c:if test='${p==usagePage.pageNo}'>active</c:if>">
                <a class="page-link" href="${pageContext.request.contextPath}/admin/usage?action=list&resStatus=${resStatus}&usagePageNo=${p}">${p}</a>
              </li>
            </c:forEach>
            <li class="page-item <c:if test='${usagePage.pageNo==usagePage.totalPages}'>disabled</c:if>">
              <a class="page-link" href="${pageContext.request.contextPath}/admin/usage?action=list&resStatus=${resStatus}&usagePageNo=${usagePage.pageNo+1}">下一页</a>
            </li>
          </ul>
        </nav>
      </c:if>
    </div>
  </div>
</div>

<!-- 归还 Modal -->
<div class="modal fade" id="checkoutModal" tabindex="-1">
  <div class="modal-dialog">
    <form class="modal-content" method="post" action="${pageContext.request.contextPath}/admin/usage">
      <input type="hidden" name="action" value="checkout"/>
      <input type="hidden" name="reservationId" id="checkoutReservationId">
      <div class="modal-header">
        <h5 class="modal-title">登记归还</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
      </div>
      <div class="modal-body">
        <div class="mb-2 text-muted small">预约ID：<span id="checkoutReservationIdText"></span></div>
        <label class="form-label">设备状况/异常备注</label>
        <textarea class="form-control" name="conditionNote" rows="3" placeholder="例如：完好/轻微划痕/缺少配件..."></textarea>
      </div>
      <div class="modal-footer">
        <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">取消</button>
        <button class="btn btn-primary" type="submit">确认归还</button>
      </div>
    </form>
  </div>
</div>

<script>
  function openCheckoutModal(id) {
    document.getElementById('checkoutReservationId').value = id;
    document.getElementById('checkoutReservationIdText').innerText = id;
  }
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>

