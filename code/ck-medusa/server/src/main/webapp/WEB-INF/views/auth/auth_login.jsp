<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="/WEB-INF/jspf/taglibs.jsp" %>
<chaos:override name="title">
  登陆
</chaos:override>

<chaos:override name="content">
  <form class="form-signin" role="form" action="${ctx}/auth/login" method="post">
    <h2 class="form-signin-heading">请登录</h2>
    <c:if test="${not empty loginErrorMsg}">
      <div class="alert alert-error controls input-large">
        <button class="close" data-dismiss="alert">×</button>
        <c:out value="${loginErrorMsg }" />
      </div>
    </c:if>
    <input class="form-control" id="username" name="username" placeholder="登录名、邮箱、手机号" required autofocus>
    <input class="form-control" id="password" name="password" placeholder="密码" required type="password">
    <input class="form-control" id="key" name="key" placeholder="KEY">
    <label for="authLevel">认证方式：</label>
    <select class="form-control" id="authLevel" name="authLevel">
      <option value="1">JDBC认证</option>
      <option value="2">JDBC+LDAP认证</option>
      <option value="3">JDBC+LDAP+KEY认证</option>
    </select>
    <button class="btn btn-lg btn-primary btn-block" type="submit">登录</button>
  </form>
</chaos:override>

<jsp:include page="__template.jsp" />
