/**
 * @param {Function} func
 * @param {number} wait
 * @param {boolean} immediate
 * @return {*}
 */
import moment from 'moment'
export function debounce(func, wait, immediate) {
  let timeout, args, context, timestamp, result;

  const later = function() {
    // 据上一次触发时间间隔
    const last = +new Date() - timestamp;

    // 上次被包装函数被调用时间间隔 last 小于设定时间间隔 wait
    if (last < wait && last > 0) {
      timeout = setTimeout(later, wait - last);
    } else {
      timeout = null;
      // 如果设定为immediate===true，因为开始边界已经调用过了此处无需调用
      if (!immediate) {
        result = func.apply(context, args);
        if (!timeout) context = args = null;
      }
    }
  };

  return function(...args) {
    context = this;
    timestamp = +new Date();
    const callNow = immediate && !timeout;
    // 如果延时不存在，重新设定延时
    if (!timeout) timeout = setTimeout(later, wait);
    if (callNow) {
      result = func.apply(context, args);
      context = args = null;
    }

    return result;
  };
}
export function getMonth(index){
  return ['1月','2月','3月','4月','5月','6月','7月','8月','9月','10月','11月','12月'][index]
}
export function getMonthIndex(index){
  return ['1月','2月','3月','4月','5月','6月','7月','8月','9月','10月','11月','12月'].indexOf(index)
}
export function getYearMonthFirstAndLastDay({now,year,month}){
  const currentNow=moment()
  const currentYear=Number(currentNow.format('YYYY'))
  const currentYearMonth=Number(currentNow.format('MM'))
  const currentYearMonthFirst=currentYear+'-'+currentYearMonth+'-'+'1'+' '+'00:00:00'
  const currentYearMonthDays=currentNow.set({year:currentYear, month:currentYearMonth-1}).daysInMonth();
  const currentYearMonthLast=currentYear+'-'+currentYearMonth+'-'+currentYearMonthDays+' '+'23:59:59'
  const months=[]
  for(let i=0;i<(currentYear>year?12:currentYearMonth);i++){
    months.push(i)
  }
  const monthList= months.map(i=>getMonth(i))
  const selectMonthDays= now.set({year, month}).daysInMonth();
  const selectFirst=year+'-'+(+(month)+1)+'-'+1+' '+'00:00:00'
  const selectMonthFirstDay=moment(new Date((year+'-'+(+(month)+1)+'-'+1+' '+'00:00:00')).getTime()).format('YYYY-MM-DD HH:mm:ss')
  const selectMonthLastDay=moment(new Date(year+'-'+(+(month)+1)+'-'+selectMonthDays+' '+'23:59:59').getTime()).format('YYYY-MM-DD HH:mm:ss')
  const isUpdateMonth=monthList.findIndex((_)=>_===monthList[month])===-1
  const selectMonthIndex=isUpdateMonth?currentYearMonth-1:month

  // console.log(currentYear>year,{
  //   selectMonthFirstDay:currentYear>year?currentYearMonthFirst:selectMonthFirstDay,
  //   selectMonthLastDay:currentYear>year?currentYearMonthLast:selectMonthLastDay,
  //   allMonths,
  //   currentYearMonthFirst,
  //   currentYearMonthLast})
  // return   {
  //   selectMonthFirstDay:selectMonthFirstDay,
  //   selectMonthLastDay:selectMonthLastDay,
  //   monthList
  // }
  console.warn( {
    month,
    isUpdateMonth,
    selectMonthIndex,
    selectMonthFirstDay:currentYear===year&&isUpdateMonth?currentYearMonthFirst:selectMonthFirstDay,
    selectMonthLastDay:currentYear===year&&isUpdateMonth?currentYearMonthLast:selectMonthLastDay,
    monthList,
    activeMonth:selectMonthIndex
  })
  return {
    selectMonthFirstDay:currentYear===year&&isUpdateMonth?currentYearMonthFirst:selectMonthFirstDay,
    selectMonthLastDay:currentYear===year&&isUpdateMonth?currentYearMonthLast:selectMonthLastDay,
    monthList,
    activeMonth:selectMonthIndex
  }
}
export function deleteProperty(obj,PropertyList){
  const newObj={...obj}
  PropertyList.forEach((Property)=>{
    if(newObj.hasOwnProperty(Property)){
      const p=newObj[Property]
      if(Object.prototype.toString.call(p)==='[object Object]'){
          p.value=''
      }
    }
  })
  return newObj
}