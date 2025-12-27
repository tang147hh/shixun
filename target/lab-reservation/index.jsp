<%@ include file="/WEB-INF/views/common/taglib.jsp" %>
<c:choose>
  <c:when test="${empty sessionScope.loginUser}">
    <c:redirect url="/login.jsp"/>
  </c:when>
  <c:when test="${sessionScope.loginUser.role == 'ADMIN'}">
    <c:redirect url="/admin/reservation?action=list&status=PENDING"/>
  </c:when>
  <c:otherwise>
    <c:redirect url="/device?action=list"/>
  </c:otherwise>
</c:choose>

