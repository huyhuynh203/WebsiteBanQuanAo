<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/header.jsp" %>

<div class="container">
    <div class="form-card">
        <h2 class="form-title">Đăng Nhập</h2>
        <p class="form-desc">Chào mừng bạn quay trở lại với ANTIGRAVITY</p>

        <!-- Thông báo lỗi đăng nhập -->
        <c:if test="${not empty error}">
            <div class="form-error">
                <i class="fa-solid fa-triangle-exclamation"></i> ${error}
            </div>
        </c:if>
        
        <!-- Thông báo đăng ký thành công -->
        <c:if test="${param.success == 'register_ok'}">
            <div class="form-success">
                <i class="fa-solid fa-circle-check"></i> Đăng ký thành công! Vui lòng đăng nhập bằng tài khoản mới.
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="POST">
            <div class="form-group">
                <label for="username" class="form-label">Tên đăng nhập (*)</label>
                <input type="text" id="username" name="username" class="form-control" placeholder="Nhập tên tài khoản" required autocomplete="username">
            </div>

            <div class="form-group" style="margin-bottom: 24px;">
                <label for="password" class="form-label">Mật khẩu (*)</label>
                <input type="password" id="password" name="password" class="form-control" placeholder="Nhập mật khẩu" required autocomplete="current-password">
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%; padding: 12px; margin-bottom: 20px;">
                Đăng Nhập
            </button>
            
            <p style="text-align: center; font-size: 0.9rem; color: var(--text-secondary);">
                Bạn chưa có tài khoản? 
                <a href="${pageContext.request.contextPath}/register" style="color: var(--accent); font-weight: 600;">Đăng ký ngay</a>
            </p>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/footer.jsp" %>
