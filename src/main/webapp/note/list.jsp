<%--
  Created by IntelliJ IDEA.
  User: rito
  Date: 2025/11/21
  Time: 11:18
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>Title</title>
</head>
<body>

</body>
</html>
<div class="col-md-9">
  <div class="data_list">
    <div class="data_list_title"><span class="glyphicon glyphicon glyphicon-th-list"></span>&nbsp;
      云记列表 </div>

    <c:if test="${empty page}">
      <h2>暂未查询到云记记录！</h2>
    </c:if>
    <c:if test="${!empty page}">
      <div class="note_datas">
        <ul>
          <c:forEach items="${page.dataList}" var="item">
            <li>
              『<fmt:formatDate value="${item.pubTime}" pattern="yyyy-MM-dd"/> 』
              <a href="note?actionName=detail&noteId=${item.noteId}">${item.title}</a> </li>
          </c:forEach>
        </ul>
      </div>
      <nav style="text-align: center">
        <ul class="pagination   center">

          <%--如果当前不是第一页，则显示上一页的按钮--%>
          <c:if test="${page.pageNum > 1}">
            <li>
              <a href="index?actionName=${action}&pageNum=${page.prePage}&title=${title}&date=${date}&typeId=${typeId}}">
                <span>上一页</span>
              </a>
            </li>
          </c:if>
          <%--导航页数--%>
          <c:forEach begin="${page.startNavPage}" end="${page.endNavPage}" var="i">
            <li <c:if test="${page.pageNum==i}">class="active"</c:if> >
              <a href="index?actionName=${action}&pageNum=${i}&title=${title}&date=${date}&typeId=${typeId}}">${i}</a>
            </li>
          </c:forEach>
          <%--如果当前不是最后一页，则显示下一页的按钮--%>
          <c:if test="${page.pageNum < page.totalPages}">
            <li>
              <a href="index?actionName=${action}&pageNum=${page.nextPage}&title=${title}&date=${date}&typeId=${typeId}}">
                <span>下一页</span>
              </a>
            </li>
          </c:if>
        </ul>
      </nav>
    </c:if>

  </div>

</div>