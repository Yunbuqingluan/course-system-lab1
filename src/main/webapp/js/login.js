'use strict';

const form = document.getElementById('loginForm');
const message = document.getElementById('message');
const submitButton = document.getElementById('loginBtn');

// 只读取课程页写入的非敏感提示文案；绝不保存密码或会话标识（指南 8.2）
const notice = sessionStorage.getItem('loginNotice');
if (notice) {
  sessionStorage.removeItem('loginNotice');
  showMessage(notice, 'notice');
}

function showMessage(text, type) {
  message.textContent = text;
  message.classList.toggle('notice', type === 'notice');
  message.classList.toggle('error', type === 'error');
}

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  showMessage('', 'none');

  const studentId = document.getElementById('studentId').value;
  const password = document.getElementById('password').value;

  submitButton.disabled = true;
  submitButton.textContent = '登录中…';

  try {
    const response = await fetch('./api/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8' },
      body: new URLSearchParams({ studentId, password }),
      credentials: 'same-origin'
    });

    let result;
    try {
      result = await response.json();
    } catch (parseError) {
      showMessage('服务器返回格式异常，请稍后重试', 'error');
      return;
    }

    if (response.ok && result && result.code === 'SUCCESS') {
      // 只保存非敏感的显示名，不保存密码或会话标识（指南 8.2）
      sessionStorage.setItem('currentStudentName', result.data.studentName || '');
      window.location.assign('./courses.html');
      return;
    }
    if (result && result.code === 'INVALID_PARAMETER') {
      showMessage('学号和密码不能为空', 'error');
    } else if (result && result.code === 'INVALID_CREDENTIALS') {
      showMessage('学号或密码错误', 'error');
    } else if (result && result.code === 'INTERNAL_ERROR') {
      showMessage('服务器内部错误，请稍后重试', 'error');
    } else {
      showMessage('登录失败，请稍后重试', 'error');
    }
  } catch (error) {
    showMessage('网络错误，请稍后重试', 'error');
  } finally {
    submitButton.disabled = false;
    submitButton.textContent = '登录';
  }
});
