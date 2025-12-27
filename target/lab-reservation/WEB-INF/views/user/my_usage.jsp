<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="pageTitle" value="我的使用记录"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/user_nav.jsp" %>

<div class="container py-4">
  <div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="mb-0">我的使用记录</h4>
    <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/reservation?action=myList">返回我的预约</a>
  </div>

  <div class="card">
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead class="table-light">
        <tr>
          <th>预约ID</th>
          <th>设备</th>
          <th>预约时间</th>
          <th>签到</th>
          <th>归还</th>
          <th>备注</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.data}" var="u">
          <tr>
            <td>${u.reservationId}</td>
            <td><c:out value="${u.deviceName}"/></td>
            <td>
              <fmt:formatDate value="${u.startTime}" pattern="yyyy-MM-dd HH:mm"/> ~
              <fmt:formatDate value="${u.endTime}" pattern="HH:mm"/>
            </td>
            <td><fmt:formatDate value="${u.checkinTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
            <td><fmt:formatDate value="${u.checkoutTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
            <td class="text-muted"><c:out value="${u.conditionNote}"/></td>
          </tr>
        </c:forEach>
        <c:if test="${empty page.data}">
          <tr><td colspan="6" class="text-center text-muted py-4">暂无数据</td></tr>
        </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <c:if test="${page.totalPages > 1}">
    <nav class="mt-3">
      <ul class="pagination">
        <li class="page-item <c:if test='${page.pageNo==1}'>disabled</c:if>">
          <a class="page-link" href="${pageContext.request.contextPath}/reservation?action=myUsage&pageNo=${page.pageNo-1}">上一页</a>
        </li>
        <c:forEach begin="1" end="${page.totalPages}" var="p">
          <li class="page-item <c:if test='${p==page.pageNo}'>active</c:if>">
            <a class="page-link" href="${pageContext.request.contextPath}/reservation?action=myUsage&pageNo=${p}">${p}</a>
          </li>
        </c:forEach>
        <li class="page-item <c:if test='${page.pageNo==page.totalPages}'>disabled</c:if>">
          <a class="page-link" href="${pageContext.request.contextPath}/reservation?action=myUsage&pageNo=${page.pageNo+1}">下一页</a>
        </li>
      </ul>
    </nav>
  </c:if>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>

