/**
 * Toast 提示工具，默认 3 秒自动消失
 */
export const showToast = (message, duration = 3000) => {
  // 移除已有的 toast
  const existing = document.querySelector('.global-toast')
  if (existing) {
    existing.style.opacity = '0'
    setTimeout(() => existing.remove(), 300)
  }

  const toast = document.createElement('div')
  toast.className = 'global-toast'
  toast.textContent = message
  toast.style.cssText = `
    position: fixed;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    background: rgba(0, 0, 0, 0.78);
    color: #fff;
    padding: 12px 22px;
    border-radius: 8px;
    font-size: 14px;
    z-index: 99999;
    pointer-events: none;
    opacity: 0;
    transition: opacity 0.3s ease;
    max-width: 80vw;
    text-align: center;
    word-break: break-all;
    line-height: 1.5;
  `
  document.body.appendChild(toast)

  requestAnimationFrame(() => {
    toast.style.opacity = '1'
  })

  setTimeout(() => {
    toast.style.opacity = '0'
    setTimeout(() => {
      if (toast.parentNode) toast.parentNode.removeChild(toast)
    }, 300)
  }, duration)
}
