<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="utf-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>404 · Không tìm thấy trang — NEWSPORTS</title>
  <link href="${ctx}/css/base.css" rel="stylesheet"/>
  <link href="${ctx}/css/pages/jsp.css" rel="stylesheet"/>
  <link href="${ctx}/css/pages/error404.css" rel="stylesheet"/>
</head>
<body class="page-shell">
  <%@ include file="/pages/common/header.jspf" %>
  <main class="not-found">
    <h1><span>404</span>Không tìm thấy trang</h1>
    <p>Đường dẫn có thể bị sai hoặc trang đã được chuyển đi.</p>
    <a href="${ctx}/home">Về trang chủ</a>
  </main>
  <%@ include file="/pages/common/footer.jspf" %>
</body>
</html>
