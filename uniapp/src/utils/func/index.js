import { BASE_URL } from '../config/index.js';
export const ClearReactiveObj = (obj) => {
    Object.keys(obj).map(key => {
        delete obj[key]
    })
}
// 处理图片
export const DisposeImageUrl = (obj) => {
	if (!obj) {
		return '';
	}
	if(obj.indexOf('http') != -1){
		return obj
	}
	let url = `${BASE_URL}${obj.replace(/api/g, "")}`;
	return url;
}
// 还原图片
export const RestoreImageUrl = (obj) => {
	let url = obj.replace(BASE_URL,"api");
	return url;
}
// 随机
export const DisposeRandom = (arr, len) => {
	// 创建一个空数组存放随机选取的元素
	var randomArr = [];
	 
	for (let i = 0; i < len; i++) {
	    // 生成一个随机索引值
	    var index = Math.floor(Math.random() * arr.length);
	    // 将该索引处的元素添加到新数组中
	    randomArr.push({
			id: arr[index].id,
			left: DisposeImageUrl(arr[index].photo),
		});
	}
	return randomArr;
}
// 随机单个
export const DisposeRandomOne = (arr) => {
	var index = Math.floor(Math.random() * arr.length);
	return index;	
}
export const BianMaData = (data) => {
	return encodeURIComponent(JSON.stringify(data))
}
export const JieMaData = (data) => {
	return  JSON.parse(decodeURIComponent(data))
}
export const TimestampToDate = (time) => {  
    const date = new Date(time);  
    const year = date.getFullYear();  
    const month = String(date.getMonth() + 1).padStart(2, '0'); // 月份从0开始，所以要加1，并补齐0  
    const day = String(date.getDate()).padStart(2, '0'); // 补齐日期  
    const convertedTime = `${year}-${month}-${day}`;  
    return convertedTime;  
}
export const TimestampToDateTime = (time) => {  
    const date = new Date(time);  
    const year = date.getFullYear();  
    const month = String(date.getMonth() + 1).padStart(2, '0'); // 月份从0开始，所以要加1，并补齐0  
    const day = String(date.getDate()).padStart(2, '0'); // 补齐日期  
    const hours = String(date.getHours()).padStart(2, '0'); // 补齐小时  
    const minutes = String(date.getMinutes()).padStart(2, '0'); // 补齐分钟  
    const seconds = String(date.getSeconds()).padStart(2, '0'); // 补齐秒  
    const convertedTime = `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;  
    return convertedTime;  
}