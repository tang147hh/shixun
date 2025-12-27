<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="pageTitle" value="我的预约"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/user_nav.jsp" %>

<div class="container py-4">
  <div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="mb-0">我的预约</h4>
    <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/device?action=list">继续预约</a>
  </div>

  <div class="card mb-3">
    <div class="card-body">
      <form class="row g-2" method="get" action="${pageContext.request.contextPath}/reservation">
        <input type="hidden" name="action" value="myList"/>
        <div class="col-md-3">
          <select class="form-select" name="status">
            <option value="">全部状态</option>
            <option value="PENDING" <c:if test="${status=='PENDING'}">selected</c:if>>待审批</option>
            <option value="APPROVED" <c:if test="${status=='APPROVED'}">selected</c:if>>已通过</option>
            <option value="REJECTED" <c:if test="${status=='REJECTED'}">selected</c:if>>已驳回</option>
            <option value="CANCELED" <c:if test="${status=='CANCELED'}">selected</c:if>>已取消</option>
            <option value="IN_USE" <c:if test="${status=='IN_USE'}">selected</c:if>>使用中</option>
            <option value="FINISHED" <c:if test="${status=='FINISHED'}">selected</c:if>>已完成</option>
          </select>
        </div>
        <div class="col-md-2 d-grid">
          <button class="btn btn-primary" type="submit">筛选</button>
        </div>
      </form>
    </div>
  </div>

  <c:if test="${not empty msg}">
    <div class="alert alert-danger"><c:out value="${msg}"/></div>
  </c:if>

  <div class="card">
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead class="table-light">
        <tr>
          <th>ID</th>
          <th>设备</th>
          <th>时间</th>
          <th>用途</th>
          <th>状态</th>
          <th>审批</th>
          <th style="width: 120px;">操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.data}" var="r">
          <tr>
            <td>${r.id}</td>
            <td><c:out value="${r.deviceName}"/></td>
            <td>
              <fmt:formatDate value="${r.startTime}" pattern="yyyy-MM-dd HH:mm"/> ~
              <fmt:formatDate value="${r.endTime}" pattern="HH:mm"/>
            </td>
            <td class="text-muted"><c:out value="${r.purpose}"/></td>
            <td><span class="badge text-bg-light"><c:out value="${r.status}"/></span></td>
            <td class="small text-muted">
              <c:if test="${not empty r.approveResult}">
                ${r.approveResult}（<c:out value="${r.approveAdminName}"/>）
              </c:if>
              <c:if test="${empty r.approveResult}">
                -
              </c:if>
            </td>
            <td>
              <c:choose>
                <c:when test="${r.status=='PENDING' || r.status=='APPROVED'}">
                  <a class="btn btn-sm btn-outline-danger"
                     onclick="return confirmAction('确认取消该预约？');"
                     href="${pageContext.request.contextPath}/reservation?action=cancel&id=${r.id}">取消</a>
                </c:when>
                <c:when test="${r.status=='IN_USE'}">
                  <button class="btn btn-sm btn-primary" data-bs-toggle="modal" data-bs-target="#checkoutModal"
                          onclick="openCheckoutModal(${r.id});">提前归还</button>
                </c:when>
                <c:otherwise>-</c:otherwise>
              </c:choose>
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
          <a class="page-link" href="${pageContext.request.contextPath}/reservation?action=myList&pageNo=${page.pageNo-1}&status=${status}">上一页</a>
        </li>
        <c:forEach begin="1" end="${page.totalPages}" var="p">
          <li class="page-item <c:if test='${p==page.pageNo}'>active</c:if>">
            <a class="page-link" href="${pageContext.request.contextPath}/reservation?action=myList&pageNo=${p}&status=${status}">${p}</a>
          </li>
        </c:forEach>
        <li class="page-item <c:if test='${page.pageNo==page.totalPages}'>disabled</c:if>">
          <a class="page-link" href="${pageContext.request.contextPath}/reservation?action=myList&pageNo=${page.pageNo+1}&status=${status}">下一页</a>
        </li>
      </ul>
    </nav>
  </c:if>
</div>

<!-- 提前归还 Modal -->
<div class="modal fade" id="checkoutModal" tabindex="-1">
  <div class="modal-dialog">
    <form class="modal-content" method="post" action="${pageContext.request.contextPath}/reservation">
      <input type="hidden" name="action" value="checkout"/>
      <input type="hidden" name="id" id="checkoutId">
      <div class="modal-header">
        <h5 class="modal-title">提前归还</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
      </div>
      <div class="modal-body">
        <div class="mb-2 text-muted small">预约ID：<span id="checkoutIdText"></span></div>
        <label class="form-label">设备状况/备注</label>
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
    document.getElementById('checkoutId').value = id;
    document.getElementById('checkoutIdText').innerText = id;
  }
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
