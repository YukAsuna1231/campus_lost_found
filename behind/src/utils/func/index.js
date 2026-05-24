export const ClearReactiveObj = (obj) => {
    Object.keys(obj).forEach(key => {
        if (typeof obj[key] === 'object') {
            delete obj[key];
            // ClearReactiveObj(obj[key]); // 递归清空嵌套对象
        } else {
            // obj[key] = ''; // 字符串属性设置为空字符串
            delete obj[key];
        }
    });
}

/**
 * 人性化时间显示
 *
 * @param {Object} datetime
 */
export const FormateTime = (datetime) => {
    if (datetime == null) return ''
  
    datetime = datetime.replace(/-/g, '/')
  
    let time = new Date()
    let outTime = new Date(datetime)
    if (/^[1-9]\d*$/.test(datetime)) {
      outTime = new Date(parseInt(datetime) * 1000)
    }
  
    if (
      time.getTime() < outTime.getTime() ||
      time.getFullYear() != outTime.getFullYear()
    ) {
      return parseTime(outTime, '{y}-{m}-{d} {h}:{i}')
    }
  
    if (time.getMonth() != outTime.getMonth()) {
      return parseTime(outTime, '{m}-{d} {h}:{i}')
    }
  
    if (time.getDate() != outTime.getDate()) {
      let day = outTime.getDate() - time.getDate()
      if (day == -1) {
        return parseTime(outTime, '昨天 {h}:{i}')
      }
  
      if (day == -2) {
        return parseTime(outTime, '前天 {h}:{i}')
      }
  
      return parseTime(outTime, '{m}-{d} {h}:{i}')
    }
  
    if (time.getHours() != outTime.getHours()) {
      return parseTime(outTime, '{h}:{i}')
    }
  
    let minutes = outTime.getMinutes() - time.getMinutes()
    if (minutes == 0) {
      return '刚刚'
    }
  
    minutes = Math.abs(minutes)
    return `${minutes}分钟前`
}
/**
 * 获取文件后缀名
 *
 * @param {String} fileName
 */
export const GetFileExt = (fileName) => {
    let ext = fileName.split('.')
    ext = ext[ext.length - 1] // 获取文件后缀名
    return ext
}
/**
 * 根据图片url下载图片
 * @param {String} imgsrc
 * @param {String} name
 */
export const DownloadImage = (imgsrc, name) => {
    //下载图片地址和图片名
    let image = new Image()
    // 解决跨域 Canvas 污染问题
    image.setAttribute('crossOrigin', 'anonymous')
    image.onload = function() {
      let canvas = document.createElement('canvas')
      canvas.width = image.width
      canvas.height = image.height
      let context = canvas.getContext('2d')
      context.drawImage(image, 0, 0, image.width, image.height)
      let url = canvas.toDataURL('image/png') //得到图片的base64编码数据
      let a = document.createElement('a') // 生成一个a元素
      let event = new MouseEvent('click') // 创建一个单击事件
      a.download = name || 'photo' // 设置图片名称
      a.href = url // 将生成的URL设置为a.href属性
      a.dispatchEvent(event) // 触发a的单击事件
    }
    image.src = imgsrc
}
/**
 * 通过图片url获取图片大小
 *
 * @param {String} imgsrc 例如图片名： D8x5f13a53dbc4b9_350x345.png
 */
export const GetImageInfo = (imgsrc) =>{
    let data = {
      width: 0,
      height: 0,
    }
    let arr = imgsrc.split('_')
    if (arr.length == 1) return data
  
    let info = arr[arr.length - 1].match(/\d+x\d+/g)
    if (info == null) return data
  
    info = info[0].split('x')
    return {
      width: parseInt(info[0]),
      height: parseInt(info[1]),
    }
}
/**
 * 时间格式化方法
 *
 * @param {(Object|string|number)} time
 * @param {String} cFormat
 * @returns {String | null}
 */
export const ParseTime = (time, cFormat) =>{
    if (arguments.length === 0) {
      return null
    }
  
    let date
    const format = cFormat || '{y}-{m}-{d} {h}:{i}:{s}'
  
    if (typeof time === 'object') {
      date = time
    } else {
      if (typeof time === 'string' && /^[0-9]+$/.test(time)) {
        time = parseInt(time)
      }
      if (typeof time === 'number' && time.toString().length === 10) {
        time = time * 1000
      }
  
      date = new Date(time.replace(/-/g, '/'))
    }
  
    const formatObj = {
      y: date.getFullYear(),
      m: date.getMonth() + 1,
      d: date.getDate(),
      h: date.getHours(),
      i: date.getMinutes(),
      s: date.getSeconds(),
      a: date.getDay(),
    }
  
    const timeStr = format.replace(/{([ymdhisa])+}/g, (result, key) => {
      const value = formatObj[key]
      // Note: getDay() returns 0 on Sunday
      if (key === 'a') {
        return ['日', '一', '二', '三', '四', '五', '六'][value]
      }
  
      return value.toString().padStart(2, '0')
    })
  
    return timeStr
}
/**
 * 剪贴板复制功能
 *
 * @param {String} value 复制内容
 * @param {Function} callback 复制成功回调方法
 */
export const CopyTextToClipboard = (value, callback) => {
    let textArea = document.createElement('textarea')
    textArea.style.background = 'transparent'
    textArea.value = value
  
    document.body.appendChild(textArea)
  
    textArea.select()
  
    try {
      document.execCommand('copy')
      if (callback) callback()
    } catch (err) {
      alert('Oops, unable to copy')
    }
  
    document.body.removeChild(textArea)
}
/**
 * 隐藏用户手机号中间四位
 *
 * @param {String} phone  手机号
 */
export const HidePhone = (phone) =>{
    return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}
/**
 * Url 替换超链接
 *
 * @param {String} text 文本
 * @param {String} color 超链接颜色
 */
export const textReplaceLink = (text, color = '#409eff') => {
    let exp = /(\b(https?|ftp|file):\/\/[-A-Z0-9+&@#\/%?=~_|!:,.;]*[-A-Z0-9+&@#\/%=~_|])/gi
    return text.replace(
      exp,
      `<a href='$1' target="_blank" style="color:${color};text-decoration: revert;">$1</a >`
    )
}
/**
 * 表格时间格式化
 */
export const FormatDate = (cellValue) => {
    if (cellValue == null || cellValue == "") return "";
    var date = new Date(cellValue)
    var year = date.getFullYear()
    var month = date.getMonth() + 1 < 10 ? '0' + (date.getMonth() + 1) : date.getMonth() + 1
    var day = date.getDate() < 10 ? '0' + date.getDate() : date.getDate()
    var hours = date.getHours() < 10 ? '0' + date.getHours() : date.getHours()
    var minutes = date.getMinutes() < 10 ? '0' + date.getMinutes() : date.getMinutes()
    var seconds = date.getSeconds() < 10 ? '0' + date.getSeconds() : date.getSeconds()
    return year + '-' + month + '-' + day + ' ' + hours + ':' + minutes + ':' + seconds
}
  
/**
 * 将毫秒数转为hh:mm:ss或mm:ss格式
 * 如果毫秒数超过60分钟，则以hh:mm:ss格式显示，反之以mm:ss格式显示
 * @param ms 毫秒数
 * @returns {string}
 */
export const TimeFormat = (ms) => { 
    let h = Math.floor(ms / 1000 / 60 / 60);
    let m = Math.floor(ms / 1000 / 60);
    let s = Math.floor(ms / 1000);
    if (h === 1) {
        // 当时间刚好是60分钟时，让它以mm:ss格式显示,即显示60:00,而不是显示01:00:00
        if (m / 60 === 1 && s % 60 === 0) {
            h = '';
            m = '60:';
        } else {
            h = '01:';
            m = addZero(m % 60) + ':';
        }
        s = addZero(s % 60);
    } else {
        h = h === 0 ? '' : addZero(h) + ':';
        m = addZero(m % 60) + ':';
        s = addZero(s % 60);
    }
    return h + m + s;
}