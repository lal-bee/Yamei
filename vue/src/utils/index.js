/**
 * 格式化时间
 * @param {Date} date 日期对象
 * @param {String} fmt 格式字符串，默认为 yyyy-MM-dd HH:mm:ss
 * @returns {String} 格式化后的字符串
 */
export function formatTime(date, fmt = 'yyyy-MM-dd HH:mm:ss') {
    if (!date) return '';
    if (typeof date === 'string') {
        date = new Date(date.replace(/-/g, '/'));
    }
    if (typeof date === 'number') {
        date = new Date(date);
    }

    const o = {
        'M+': date.getMonth() + 1, // 月份
        'd+': date.getDate(), // 日
        'H+': date.getHours(), // 小时
        'm+': date.getMinutes(), // 分
        's+': date.getSeconds(), // 秒
        'q+': Math.floor((date.getMonth() + 3) / 3), // 季度
        'S': date.getMilliseconds() // 毫秒
    };

    if (/(y+)/.test(fmt)) {
        fmt = fmt.replace(RegExp.$1, (date.getFullYear() + '').substr(4 - RegExp.$1.length));
    }

    for (let k in o) {
        if (new RegExp('(' + k + ')').test(fmt)) {
            fmt = fmt.replace(RegExp.$1, (RegExp.$1.length === 1) ? (o[k]) : (('00' + o[k]).substr(('' + o[k]).length)));
        }
    }

    return fmt;
}

/**
 * 格式化文件大小
 * @param {Number} size 文件大小（字节）
 * @returns {String} 格式化后的文件大小
 */
export function formatFileSize(size) {
    if (!size) return '0 B';

    const units = ['B', 'KB', 'MB', 'GB', 'TB'];
    let index = 0;
    while (size >= 1024 && index < units.length - 1) {
        size /= 1024;
        index++;
    }

    return size.toFixed(2) + ' ' + units[index];
}

/**
 * 截取字符串，超出部分显示省略号
 * @param {String} str 原字符串
 * @param {Number} len 最大长度
 * @returns {String} 截取后的字符串
 */
export function truncateString(str, len = 20) {
    if (!str) return '';
    if (str.length <= len) return str;
    return str.substring(0, len) + '...';
} 