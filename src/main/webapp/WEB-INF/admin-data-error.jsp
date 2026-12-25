<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Thông báo quản trị — NEWSPORTS</title>
  <link rel="stylesheet" href="${ctx}/css/base.css">
  <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
</head>
<body>
  <main class="panel" style="max-width: 560px; margin: 12vh auto; padding: 32px">
    <h1>Thông báo quản trị</h1>
    <p role="alert" style="margin: 20px 0"><c:out value="${dataMessage}"/></p>
    <a class="jsp-btn" href="${ctx}${returnPath}">Quay lại trang quản lý</a>
  </main>
</body>
</html>
