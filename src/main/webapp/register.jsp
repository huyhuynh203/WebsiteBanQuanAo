<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/header.jsp" %>

<div class="container">
    <div class="form-card" style="max-width: 500px; margin: 40px auto;">
        <h2 class="form-title">Đăng Ký Tài Khoản</h2>
        <p class="form-desc">Trở thành thành viên để nhận nhiều ưu đãi thời trang hấp dẫn</p>

        <!-- Thông báo lỗi đăng ký -->
        <c:if test="${not empty error}">
            <div class="form-error">
                <i class="fa-solid fa-triangle-exclamation"></i> ${error}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/register" method="POST">
            <div class="form-group">
                <label for="username" class="form-label">Tên đăng nhập (*)</label>
                <input type="text" id="username" name="username" class="form-control" placeholder="Tên tài khoản (viết liền không dấu)" required>
            </div>

            <div class="form-group">
                <label for="password" class="form-label">Mật khẩu (*)</label>
                <input type="password" id="password" name="password" class="form-control" placeholder="Nhập mật khẩu của bạn" required>
            </div>

            <div class="form-group">
                <label for="email" class="form-label">Địa chỉ Email (*)</label>
                <input type="email" id="email" name="email" class="form-control" placeholder="email@viethong.com" required>
            </div>

            <div class="form-group">
                <label for="fullname" class="form-label">Họ và tên (*)</label>
                <input type="text" id="fullname" name="fullname" class="form-control" placeholder="Nhập họ và tên đầy đủ" required>
            </div>

            <div class="form-group">
                <label for="phone" class="form-label">Số điện thoại</label>
                <input type="text" id="phone" name="phone" class="form-control" placeholder="Nhập số điện thoại liên lạc">
            </div>

            <div class="form-group" style="margin-bottom: 24px;">
                <label for="address" class="form-label">Địa chỉ mặc định</label>
                <textarea id="address" name="address" rows="2" class="form-control" placeholder="Số nhà, tên đường, quận/huyện..." style="resize: none;"></textarea>
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%; padding: 12px; margin-bottom: 20px;">
                Đăng Ký Tài Khoản
            </button>
            
            <p style="text-align: center; font-size: 0.9rem; color: var(--text-secondary);">
                Bạn đã có tài khoản? 
                <a href="${pageContext.request.contextPath}/login" style="color: var(--accent); font-weight: 600;">Đăng nhập ngay</a>
            </p>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/footer.jsp" %>
