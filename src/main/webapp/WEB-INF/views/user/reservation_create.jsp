<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:set var="pageTitle" value="发起预约"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/user_nav.jsp" %>

<div class="container py-4" style="max-width: 900px;">
  <div class="card shadow-sm">
    <div class="card-body">
      <h4 class="mb-3">发起预约</h4>
      <c:if test="${not empty msg}">
        <div class="alert alert-danger"><c:out value="${msg}"/></div>
      </c:if>

      <div class="mb-3">
        <div class="fw-semibold">设备</div>
        <div class="text-muted">#${device.id} ｜ <c:out value="${device.name}"/> ｜ <c:out value="${device.category}"/> ｜ <c:out value="${device.location}"/></div>
      </div>

      <form method="post" action="${pageContext.request.contextPath}/reservation" id="resForm">
        <input type="hidden" name="action" value="create"/>
        <input type="hidden" name="deviceId" value="${device.id}"/>

        <div class="row g-3">
          <div class="col-md-4">
            <label class="form-label">日期</label>
            <input type="date" name="date" class="form-control" required value="${param.date}">
          </div>
          <div class="col-md-4">
            <label class="form-label">开始时间</label>
            <input type="time" name="startTime" class="form-control" required value="${param.startTime}">
          </div>
          <div class="col-md-4">
            <label class="form-label">结束时间</label>
            <input type="time" name="endTime" class="form-control" required value="${param.endTime}">
          </div>
          <div class="col-12">
            <label class="form-label">用途说明</label>
            <textarea name="purpose" class="form-control" rows="3" placeholder="例如：课程实验 / 科研测试">${param.purpose}</textarea>
          </div>
        </div>

        <div class="mt-3 d-flex gap-2">
          <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/device?action=detail&id=${device.id}">返回</a>
          <button class="btn btn-primary" type="submit">提交申请</button>
        </div>
      </form>
    </div>
  </div>
</div>

<script>
  document.getElementById('resForm').addEventListener('submit', function(e){
    var start = this.querySelector('input[name="startTime"]').value;
    var end = this.querySelector('input[name="endTime"]').value;
    if (start && end && end <= start) {
      e.preventDefault();
      alert('结束时间必须晚于开始时间');
    }
  });
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>

