<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="pageTitle" value="编辑设备"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/admin_nav.jsp" %>

<div class="container py-4" style="max-width: 900px;">
  <div class="card">
    <div class="card-body">
      <h4 class="mb-3">编辑设备 #${device.id}</h4>
      <form method="post" action="${pageContext.request.contextPath}/admin/device">
        <input type="hidden" name="action" value="update"/>
        <input type="hidden" name="id" value="${device.id}"/>
        <div class="row g-3">
          <div class="col-md-6">
            <label class="form-label">名称</label>
            <input name="name" class="form-control" required value="${device.name}">
          </div>
          <div class="col-md-6">
            <label class="form-label">类别</label>
            <input name="category" class="form-control" required value="${device.category}">
          </div>
          <div class="col-md-6">
            <label class="form-label">型号</label>
            <input name="model" class="form-control" value="${device.model}">
          </div>
          <div class="col-md-6">
            <label class="form-label">位置</label>
            <input name="location" class="form-control" value="${device.location}">
          </div>
          <div class="col-md-6">
            <label class="form-label">状态</label>
            <select class="form-select" name="status">
              <option value="AVAILABLE" <c:if test="${device.status=='AVAILABLE'}">selected</c:if>>空闲</option>
              <option value="RESERVED" <c:if test="${device.status=='RESERVED'}">selected</c:if>>已预约</option>
              <option value="IN_USE" <c:if test="${device.status=='IN_USE'}">selected</c:if>>使用中</option>
              <option value="MAINTENANCE" <c:if test="${device.status=='MAINTENANCE'}">selected</c:if>>维修</option>
              <option value="SCRAPPED" <c:if test="${device.status=='SCRAPPED'}">selected</c:if>>报废</option>
            </select>
          </div>
          <div class="col-12">
            <label class="form-label">描述</label>
            <textarea name="description" class="form-control" rows="3">${device.description}</textarea>
          </div>
        </div>
        <div class="mt-3 d-flex gap-2">
          <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/device?action=list">返回</a>
          <button class="btn btn-primary" type="submit">保存</button>
        </div>
      </form>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>

