<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/header.jsp" %>

<div class="container products-layout">
    <!-- Sidebar Bộ Lọc -->
    <aside class="sidebar-filter">
        <form action="${pageContext.request.contextPath}/products" method="GET">
            <!-- Tìm kiếm -->
            <div class="filter-section">
                <h4 class="filter-title">Tìm kiếm</h4>
                <input type="text" name="q" placeholder="Nhập tên sản phẩm..." class="form-control" value="${selectedSearch}">
            </div>
            
            <!-- Danh mục -->
            <div class="filter-section">
                <h4 class="filter-title">Danh mục</h4>
                <select name="categoryId" class="form-control" style="width: 100%; background-color: var(--bg-primary); border: 1px solid var(--border-color);">
                    <option value="">Tất cả danh mục</option>
                    <c:forEach var="cat" items="${categoriesList}">
                        <option value="${cat.id}" ${selectedCategory == cat.id ? 'selected' : ''}>${cat.name}</option>
                    </c:forEach>
                </select>
            </div>

            <!-- Thương hiệu -->
            <div class="filter-section">
                <h4 class="filter-title">Thương hiệu</h4>
                <select name="brandId" class="form-control" style="width: 100%; background-color: var(--bg-primary); border: 1px solid var(--border-color);">
                    <option value="">Tất cả thương hiệu</option>
                    <c:forEach var="br" items="${brandsList}">
                        <option value="${br.id}" ${selectedBrand == br.id ? 'selected' : ''}>${br.name}</option>
                    </c:forEach>
                </select>
            </div>

            <!-- Màu sắc -->
            <div class="filter-section">
                <h4 class="filter-title">Màu sắc</h4>
                <select name="color" class="form-control" style="width: 100%; background-color: var(--bg-primary); border: 1px solid var(--border-color);">
                    <option value="">Tất cả màu sắc</option>
                    <c:forEach var="col" items="${colorsList}">
                        <option value="${col}" ${selectedColor == col ? 'selected' : ''}>${col}</option>
                    </c:forEach>
                </select>
            </div>

            <!-- Kích thước (Size) -->
            <div class="filter-section">
                <h4 class="filter-title">Kích thước (Size)</h4>
                <select name="size" class="form-control" style="width: 100%; background-color: var(--bg-primary); border: 1px solid var(--border-color);">
                    <option value="">Tất cả size</option>
                    <c:forEach var="sz" items="${sizesList}">
                        <option value="${sz}" ${selectedSize == sz ? 'selected' : ''}>${sz}</option>
                    </c:forEach>
                </select>
            </div>

            <!-- Khoảng giá -->
            <div class="filter-section">
                <h4 class="filter-title">Khoảng giá (đ)</h4>
                <div style="display: flex; gap: 10px; align-items: center;">
                    <input type="number" name="minPrice" placeholder="Từ" class="form-control" style="width: 45%;" value="${selectedMinPrice}">
                    <span>-</span>
                    <input type="number" name="maxPrice" placeholder="Đến" class="form-control" style="width: 45%;" value="${selectedMaxPrice}">
                </div>
            </div>

            <!-- Sắp xếp -->
            <div class="filter-section">
                <h4 class="filter-title">Sắp xếp theo</h4>
                <select name="sortBy" class="form-control" style="width: 100%; background-color: var(--bg-primary); border: 1px solid var(--border-color);">
                    <option value="">Mặc định</option>
                    <option value="price_asc" ${'price_asc'.equalsIgnoreCase(selectedSortBy) ? 'selected' : ''}>Giá: Thấp đến Cao</option>
                    <option value="price_desc" ${'price_desc'.equalsIgnoreCase(selectedSortBy) ? 'selected' : ''}>Giá: Cao đến Thấp</option>
                    <option value="newest" ${'newest'.equalsIgnoreCase(selectedSortBy) ? 'selected' : ''}>Mới nhất</option>
                    <option value="best_seller" ${'best_seller'.equalsIgnoreCase(selectedSortBy) ? 'selected' : ''}>Bán chạy nhất</option>
                </select>
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%; margin-bottom: 12px;">Áp Dụng Lọc</button>
            <a href="${pageContext.request.contextPath}/products" class="btn btn-secondary" style="width: 100%; text-align: center;">Xóa Bộ Lọc</a>
        </form>
    </aside>

    <!-- Danh Sách Sản Phẩm -->
    <div>
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px;">
            <h2 class="section-title" style="margin-bottom: 0;">Danh Sách Sản Phẩm</h2>
            <span style="color: var(--text-secondary); font-weight: 500;">Tìm thấy ${products.size()} sản phẩm</span>
        </div>

        <c:choose>
            <c:when test="${not empty products}">
                <div class="grid-products" style="grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));">
                    <c:forEach var="prod" items="${products}">
                        <div class="product-card">
                            <c:if test="${prod.discountPrice != null && prod.discountPrice > 0}">
                                <span class="product-badge">SALE</span>
                            </c:if>
                            <div class="product-image-wrapper">
                                <c:choose>
                                    <c:when test="${not empty prod.primaryImage}">
                                        <img src="${prod.primaryImage.startsWith('http') ? prod.primaryImage : pageContext.request.contextPath.concat('/').concat(prod.primaryImage)}" alt="${prod.name}">
                                    </c:when>
                                    <c:otherwise>
                                        <img src="${pageContext.request.contextPath}/assets/images/placeholder.jpg" alt="${prod.name}">
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <div class="product-info">
                                <div class="product-brand">${prod.brandName}</div>
                                <h4 class="product-name"><a href="${pageContext.request.contextPath}/product-detail?id=${prod.id}">${prod.name}</a></h4>
                                <div class="product-price-wrapper">
                                    <c:choose>
                                        <c:when test="${prod.discountPrice != null && prod.discountPrice > 0}">
                                            <span class="product-price discounted">
                                                <fmt:formatNumber value="${prod.discountPrice}" type="currency" currencySymbol="đ" maxFractionDigits="0"/>
                                            </span>
                                            <span class="product-old-price">
                                                <fmt:formatNumber value="${prod.price}" type="currency" currencySymbol="đ" maxFractionDigits="0"/>
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="product-price">
                                                <fmt:formatNumber value="${prod.price}" type="currency" currencySymbol="đ" maxFractionDigits="0"/>
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <div style="text-align: center; padding: 80px 0; background-color: var(--bg-secondary); border-radius: var(--radius-md); border: 1px solid var(--border-color);">
                    <i class="fa-solid fa-folder-open" style="font-size: 3rem; color: var(--text-muted); margin-bottom: 16px;"></i>
                    <h3 style="margin-bottom: 8px;">Không tìm thấy sản phẩm nào</h3>
                    <p style="color: var(--text-secondary);">Vui lòng thử lại với các tiêu chí lọc khác.</p>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%@ include file="/WEB-INF/views/footer.jsp" %>
