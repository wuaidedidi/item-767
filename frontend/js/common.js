/**
 * 药店进销存管理系统
 * 通用工具模块
 */

// Toast 通知
const showToast = (message, type = 'success') => {
    // 移除现有的 toast
    const existingToasts = document.querySelectorAll('.custom-toast');
    existingToasts.forEach(t => t.remove());
    
    // 如果容器不存在则创建
    let container = document.querySelector('.toast-container');
    if (!container) {
        container = document.createElement('div');
        container.className = 'toast-container';
        document.body.appendChild(container);
    }
    
    // 创建 toast
    const toast = document.createElement('div');
    toast.className = `custom-toast ${type}`;
    
    const icons = {
        success: 'bi-check-circle-fill',
        error: 'bi-x-circle-fill',
        warning: 'bi-exclamation-triangle-fill'
    };
    
    toast.innerHTML = `
        <i class="bi ${icons[type]} toast-icon"></i>
        <span class="toast-message">${message}</span>
        <button class="toast-close" onclick="this.parentElement.remove()">
            <i class="bi bi-x"></i>
        </button>
    `;
    
    container.appendChild(toast);
    
    // 3秒后自动移除
    setTimeout(() => {
        toast.remove();
    }, 3000);
};

// 检查登录状态
const checkAuth = () => {
    const token = localStorage.getItem('token');
    const user = localStorage.getItem('user');
    
    if (!token || !user) {
        window.location.href = '/index.html';
        return null;
    }
    
    return JSON.parse(user);
};

// 退出登录
const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = '/index.html';
};

// 格式化日期
const formatDate = (dateStr) => {
    if (!dateStr) return '-';
    const date = new Date(dateStr);
    return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
};

// 格式化金额
const formatCurrency = (amount) => {
    if (amount === null || amount === undefined) return '¥0.00';
    return '¥' + parseFloat(amount).toFixed(2);
};

// 获取状态标签
const getStatusBadge = (status, type = 'default') => {
    if (type === 'order') {
        const statusMap = {
            0: { class: 'badge-pending', text: '待确认' },
            1: { class: 'badge-confirmed', text: '已确认' },
            2: { class: 'badge-cancelled', text: '已取消' }
        };
        const s = statusMap[status] || { class: 'badge-pending', text: '未知' };
        return `<span class="badge-status ${s.class}">${s.text}</span>`;
    }
    
    const statusMap = {
        1: { class: 'badge-enabled', text: '启用' },
        0: { class: 'badge-disabled', text: '禁用' }
    };
    const s = statusMap[status] || { class: 'badge-disabled', text: '未知' };
    return `<span class="badge-status ${s.class}">${s.text}</span>`;
};

// 渲染分页
const renderPagination = (containerId, current, total, size, onPageChange) => {
    const container = document.getElementById(containerId);
    if (!container) return;
    
    const totalPages = Math.ceil(total / size);
    if (totalPages <= 1) {
        container.innerHTML = '';
        return;
    }
    
    let html = '<nav><ul class="pagination justify-content-center">';
    
    // 上一页
    html += `
        <li class="page-item ${current <= 1 ? 'disabled' : ''}">
            <a class="page-link" href="#" data-page="${current - 1}">
                <i class="bi bi-chevron-left"></i>
            </a>
        </li>
    `;
    
    // 页码
    const startPage = Math.max(1, current - 2);
    const endPage = Math.min(totalPages, current + 2);
    
    if (startPage > 1) {
        html += `<li class="page-item"><a class="page-link" href="#" data-page="1">1</a></li>`;
        if (startPage > 2) {
            html += `<li class="page-item disabled"><span class="page-link">...</span></li>`;
        }
    }
    
    for (let i = startPage; i <= endPage; i++) {
        html += `
            <li class="page-item ${i === current ? 'active' : ''}">
                <a class="page-link" href="#" data-page="${i}">${i}</a>
            </li>
        `;
    }
    
    if (endPage < totalPages) {
        if (endPage < totalPages - 1) {
            html += `<li class="page-item disabled"><span class="page-link">...</span></li>`;
        }
        html += `<li class="page-item"><a class="page-link" href="#" data-page="${totalPages}">${totalPages}</a></li>`;
    }
    
    // 下一页
    html += `
        <li class="page-item ${current >= totalPages ? 'disabled' : ''}">
            <a class="page-link" href="#" data-page="${current + 1}">
                <i class="bi bi-chevron-right"></i>
            </a>
        </li>
    `;
    
    html += '</ul></nav>';
    container.innerHTML = html;
    
    // 绑定事件
    container.querySelectorAll('.page-link[data-page]').forEach(link => {
        link.addEventListener('click', (e) => {
            e.preventDefault();
            const page = parseInt(link.dataset.page);
            if (page >= 1 && page <= totalPages && page !== current) {
                onPageChange(page);
            }
        });
    });
};

// 确认对话框
const showConfirm = (message, onConfirm) => {
    // 如果不存在则创建弹窗
    let modal = document.getElementById('confirmModal');
    if (!modal) {
        const modalHtml = `
            <div class="modal fade" id="confirmModal" tabindex="-1">
                <div class="modal-dialog modal-dialog-centered">
                    <div class="modal-content">
                        <div class="modal-header">
                            <h5 class="modal-title">确认操作</h5>
                            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                        </div>
                        <div class="modal-body">
                            <p id="confirmMessage"></p>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">取消</button>
                            <button type="button" class="btn btn-primary" id="confirmBtn">确定</button>
                        </div>
                    </div>
                </div>
            </div>
        `;
        document.body.insertAdjacentHTML('beforeend', modalHtml);
        modal = document.getElementById('confirmModal');
    }
    
    document.getElementById('confirmMessage').textContent = message;
    
    const bsModal = new bootstrap.Modal(modal);
    
    const confirmBtn = document.getElementById('confirmBtn');
    const newConfirmBtn = confirmBtn.cloneNode(true);
    confirmBtn.parentNode.replaceChild(newConfirmBtn, confirmBtn);
    
    newConfirmBtn.addEventListener('click', () => {
        bsModal.hide();
        onConfirm();
    });
    
    bsModal.show();
};

// 初始化用户信息
const initUserInfo = () => {
    const user = checkAuth();
    if (!user) return;
    
    const userNameEl = document.querySelector('.user-name');
    const userRoleEl = document.querySelector('.user-role');
    const userAvatarEl = document.querySelector('.user-avatar');
    
    if (userNameEl) userNameEl.textContent = user.realName || user.username;
    if (userRoleEl) userRoleEl.textContent = user.role === 1 ? '管理员' : '员工';
    if (userAvatarEl) userAvatarEl.textContent = (user.realName || user.username).charAt(0).toUpperCase();
    
    // 非管理员隐藏管理员菜单
    if (user.role !== 1) {
        document.querySelectorAll('.admin-only').forEach(el => el.style.display = 'none');
    }
};

// 设置活动菜单
const setActiveMenu = (menuId) => {
    document.querySelectorAll('.menu-item').forEach(item => {
        item.classList.remove('active');
    });
    const activeItem = document.getElementById(menuId);
    if (activeItem) activeItem.classList.add('active');
};

// 加载遮罩
const showLoading = () => {
    let overlay = document.querySelector('.loading-overlay');
    if (!overlay) {
        overlay = document.createElement('div');
        overlay.className = 'loading-overlay';
        overlay.innerHTML = '<div class="loading-spinner"></div>';
        document.body.appendChild(overlay);
    }
    overlay.style.display = 'flex';
};

const hideLoading = () => {
    const overlay = document.querySelector('.loading-overlay');
    if (overlay) overlay.style.display = 'none';
};
