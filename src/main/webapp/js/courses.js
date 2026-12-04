'use strict';

const statusText = document.getElementById('status');
const rows = document.getElementById('courseRows');
const tableWrap = document.getElementById('tableWrap');
const emptyState = document.getElementById('emptyState');
const courseCount = document.getElementById('courseCount');
const welcome = document.getElementById('welcome');

// 只显示登录时保存的非敏感姓名；不读取密码或会话标识（指南 8.2）
const studentName = sessionStorage.getItem('currentStudentName');
if (studentName) {
  welcome.textContent = '欢迎，' + studentName;
}

(async () => {
  try {
    const response = await fetch('./api/courses', { credentials: 'same-origin' });
    let result;
    try {
      result = await response.json();
    } catch (parseError) {
      statusText.textContent = '服务器返回格式异常，请稍后重试';
      return;
    }

    if (response.status === 401 || (result && result.code === 'UNAUTHORIZED')) {
      // 只写入非敏感提示文案；不保存密码或会话标识（指南 8.2）
      sessionStorage.removeItem('currentStudentName');
      sessionStorage.setItem('loginNotice', '会话已失效或尚未登录，请重新登录');
      window.location.replace('./index.html');
      return;
    }
    if (!response.ok || !result || result.code !== 'SUCCESS') {
      statusText.textContent = result && result.code === 'INTERNAL_ERROR'
        ? '服务器内部错误，请稍后重试'
        : '加载课程失败，请稍后重试';
      return;
    }

    const courses = Array.isArray(result.data) ? result.data : [];
    if (courses.length === 0) {
      tableWrap.hidden = true;
      emptyState.hidden = false;
      courseCount.textContent = '0';
      return;
    }

    for (const course of courses) {
      const tr = document.createElement('tr');

      const idCell = document.createElement('td');
      idCell.className = 'course-id';
      idCell.textContent = String(course.courseId);

      const nameCell = document.createElement('td');
      nameCell.className = 'course-name';
      nameCell.textContent = String(course.courseName);

      const teacherCell = document.createElement('td');
      teacherCell.textContent = String(course.teacherName);

      const creditsCell = document.createElement('td');
      creditsCell.textContent = String(course.credits);

      const capacityCell = document.createElement('td');
      capacityCell.textContent = String(course.capacity);

      const remainingCell = document.createElement('td');
      const badge = document.createElement('span');
      badge.className = 'badge';
      badge.textContent = String(course.remaining);
      remainingCell.appendChild(badge);

      tr.append(idCell, nameCell, teacherCell, creditsCell, capacityCell, remainingCell);
      rows.appendChild(tr);
    }
    courseCount.textContent = String(courses.length);
  } catch (error) {
    statusText.textContent = '网络错误，请稍后重试';
  }
})();
