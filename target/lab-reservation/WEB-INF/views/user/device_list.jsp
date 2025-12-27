<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="pageTitle" value="设备列表"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/user_nav.jsp" %>

<div class="container py-4">
  <div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="mb-0">设备列表</h4>
  </div>

  <div class="card mb-3">
    <div class="card-body">
      <form class="row g-2" method="get" action="${pageContext.request.contextPath}/device">
        <input type="hidden" name="action" value="list"/>
        <div class="col-md-4">
          <input class="form-control" name="keyword" placeholder="名称/型号/位置" value="${keyword}">
        </div>
        <div class="col-md-3">
          <select class="form-select" name="category">
            <option value="">全部类别</option>
            <c:forEach items="${categories}" var="c">
              <option value="${c}" <c:if test="${c==category}">selected</c:if>><c:out value="${c}"/></option>
            </c:forEach>
          </select>
        </div>
        <div class="col-md-3">
          <select class="form-select" name="status">
            <option value="">全部状态</option>
            <option value="AVAILABLE" <c:if test="${status=='AVAILABLE'}">selected</c:if>>空闲</option>
            <option value="RESERVED" <c:if test="${status=='RESERVED'}">selected</c:if>>已预约</option>
            <option value="IN_USE" <c:if test="${status=='IN_USE'}">selected</c:if>>使用中</option>
            <option value="MAINTENANCE" <c:if test="${status=='MAINTENANCE'}">selected</c:if>>维修</option>
            <option value="SCRAPPED" <c:if test="${status=='SCRAPPED'}">selected</c:if>>报废</option>
          </select>
        </div>
        <div class="col-md-2 d-grid">
          <button class="btn btn-primary" type="submit">搜索</button>
        </div>
      </form>
    </div>
  </div>

  <div class="card">
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead class="table-light">
        <tr>
          <th>ID</th>
          <th>名称</th>
          <th>类别</th>
          <th>型号</th>
          <th>位置</th>
          <th>状态</th>
          <th style="width: 180px;">操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.data}" var="d">
          <tr>
            <td>${d.id}</td>
            <td><c:out value="${d.name}"/></td>
            <td><c:out value="${d.category}"/></td>
            <td><c:out value="${d.model}"/></td>
            <td><c:out value="${d.location}"/></td>
            <td>
              <c:choose>
                <c:when test="${d.status=='AVAILABLE'}"><span class="badge text-bg-success badge-status">空闲</span></c:when>
                <c:when test="${d.status=='RESERVED'}"><span class="badge text-bg-warning badge-status">已预约</span></c:when>
                <c:when test="${d.status=='IN_USE'}"><span class="badge text-bg-primary badge-status">使用中</span></c:when>
                <c:when test="${d.status=='MAINTENANCE'}"><span class="badge text-bg-secondary badge-status">维修</span></c:when>
                <c:otherwise><span class="badge text-bg-dark badge-status">报废</span></c:otherwise>
              </c:choose>
            </td>
            <td>
              <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/device?action=detail&id=${d.id}">详情</a>
              <a class="btn btn-sm btn-success <c:if test='${d.status!="AVAILABLE"}'>disabled</c:if>"
                 href="${pageContext.request.contextPath}/reservation?action=createPage&deviceId=${d.id}">预约</a>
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
          <a class="page-link" href="${pageContext.request.contextPath}/device?action=list&pageNo=${page.pageNo-1}&keyword=${keyword}&category=${category}&status=${status}">上一页</a>
        </li>
        <c:forEach begin="1" end="${page.totalPages}" var="p">
          <li class="page-item <c:if test='${p==page.pageNo}'>active</c:if>">
            <a class="page-link" href="${pageContext.request.contextPath}/device?action=list&pageNo=${p}&keyword=${keyword}&category=${category}&status=${status}">${p}</a>
          </li>
        </c:forEach>
        <li class="page-item <c:if test='${page.pageNo==page.totalPages}'>disabled</c:if>">
          <a class="page-link" href="${pageContext.request.contextPath}/device?action=list&pageNo=${page.pageNo+1}&keyword=${keyword}&category=${category}&status=${status}">下一页</a>
        </li>
      </ul>
    </nav>
  </c:if>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
