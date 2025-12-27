<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="pageTitle" value="用户管理"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/admin_nav.jsp" %>

<div class="container py-4">
  <div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="mb-0">用户管理</h4>
  </div>

  <c:if test="${not empty msg}">
    <div class="alert alert-danger"><c:out value="${msg}"/></div>
  </c:if>
  <c:if test="${not empty param.reset}">
    <div class="alert alert-success">已重置密码为 123456</div>
  </c:if>

  <div class="card mb-3">
    <div class="card-body">
      <form class="row g-2" method="get" action="${pageContext.request.contextPath}/admin/user">
        <input type="hidden" name="action" value="list"/>
        <div class="col-md-5">
          <input class="form-control" name="keyword" placeholder="用户名/姓名/手机号" value="${keyword}">
        </div>
        <div class="col-md-3">
          <select class="form-select" name="role">
            <option value="">全部角色</option>
            <option value="USER" <c:if test="${role=='USER'}">selected</c:if>>普通用户</option>
            <option value="ADMIN" <c:if test="${role=='ADMIN'}">selected</c:if>>管理员</option>
          </select>
        </div>
        <div class="col-md-2 d-grid">
          <button class="btn btn-dark" type="submit">搜索</button>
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
          <th>用户名</th>
          <th>姓名</th>
          <th>手机号</th>
          <th>角色</th>
          <th>状态</th>
          <th style="width: 220px;">操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${page.data}" var="u">
          <tr>
            <td>${u.id}</td>
            <td><c:out value="${u.username}"/></td>
            <td><c:out value="${u.realName}"/></td>
            <td><c:out value="${u.phone}"/></td>
            <td><span class="badge text-bg-light">${u.role}</span></td>
            <td>
              <c:choose>
                <c:when test="${u.status=='ACTIVE'}"><span class="badge text-bg-success">启用</span></c:when>
                <c:otherwise><span class="badge text-bg-secondary">禁用</span></c:otherwise>
              </c:choose>
            </td>
            <td>
              <c:if test="${u.role!='ADMIN'}">
                <c:choose>
                  <c:when test="${u.status=='ACTIVE'}">
                    <a class="btn btn-sm btn-outline-warning"
                       href="${pageContext.request.contextPath}/admin/user?action=toggle&id=${u.id}&status=DISABLED"
                       onclick="return confirmAction('确认禁用该用户？');">禁用</a>
                  </c:when>
                  <c:otherwise>
                    <a class="btn btn-sm btn-outline-success"
                       href="${pageContext.request.contextPath}/admin/user?action=toggle&id=${u.id}&status=ACTIVE"
                       onclick="return confirmAction('确认启用该用户？');">启用</a>
                  </c:otherwise>
                </c:choose>
              </c:if>
              <a class="btn btn-sm btn-outline-danger"
                 href="${pageContext.request.contextPath}/admin/user?action=resetPwd&id=${u.id}"
                 onclick="return confirmAction('确认重置密码为 123456？');">重置密码</a>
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
          <a class="page-link" href="${pageContext.request.contextPath}/admin/user?action=list&pageNo=${page.pageNo-1}&keyword=${keyword}&role=${role}">上一页</a>
        </li>
        <c:forEach begin="1" end="${page.totalPages}" var="p">
          <li class="page-item <c:if test='${p==page.pageNo}'>active</c:if>">
            <a class="page-link" href="${pageContext.request.contextPath}/admin/user?action=list&pageNo=${p}&keyword=${keyword}&role=${role}">${p}</a>
          </li>
        </c:forEach>
        <li class="page-item <c:if test='${page.pageNo==page.totalPages}'>disabled</c:if>">
          <a class="page-link" href="${pageContext.request.contextPath}/admin/user?action=list&pageNo=${page.pageNo+1}&keyword=${keyword}&role=${role}">下一页</a>
        </li>
      </ul>
    </nav>
  </c:if>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>

