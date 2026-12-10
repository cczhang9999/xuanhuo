import {
  Message
} from 'element-ui'
import {
  getToken,
} from '@/assets/js/auth'
import store from '@/store'

const waitTime = 10000;

const getSocket = (url, params, callback) => {
  let socket;

  if (typeof (WebSocket) === 'undefined') {
    console.log('您的浏览器不支持WebSocket');
  } else {
    console.log('您的浏览器支持WebSocket');
    
    // if (url.startsWith('ws:') && url.endsWith('/ws')) {
    //   url += '?Auth-Token=' + getToken();
    // }
    console.log(` socket store ...`, store);
    // if (url.endsWith('/ws')) {
    //   url += '/' + store.getters.user_id;
    // }
    console.log(` getSocket url [${url}]`);
    socket = new WebSocket(url);
    let tid = new Date().getTime();
    if (params && params.wsts) {
      tid = params.wsts;
      delete params.wsts;
    }
    socket.onopen = function (a, b, c ) {
      console.log('Socket 已打开');
      // socket.send(params);
      let actions = {
        'Auth-Token': getToken(),
        ts: tid,
      }; //请根据实际项目需要进行修改
      socket.send(JSON.stringify(actions));
      // setTimeout(()=>{
      //   polling(socket, tid);
      // }, waitTime);
    };

    // 获得消息事件
    socket.onmessage = function (msg) {
      let info = msg.data
      if (info === 'ok') {
        socket.send(params);
      }
      if (tid) {
        msg.wsId = tid + '';
      }
      callback(msg, socket);
    };

    // 关闭事件
    socket.onclose = (ev) => {
      console.log(ev);
      if (ev.code == 1006 ) {
        getSocket(url, params, callback)
      }
      if (!ev.wasClean ) {
        // 暂时性关闭提示（碍眼），之后再考虑解决方式 2022-01-31
        // Message({
        //   showClose: true,
        //   message: `Socket 已关闭` + ev.code,
        //   type: 'error',
        //   duration: 0
        // })
      } else {
        if (ev.code == 1006 ) {
          // 暂时性关闭提示（碍眼），之后再考虑解决方式 2022-01-31
          // Message({
          //   showClose: true,
          //   message: `Socket 已关闭` + ev.code,
          //   type: 'error',
          //   duration: 0
          // })
        }
      }

    };

    // 发生了错误事件
    socket.onerror = function () {
      console.log('Socket 发生了错误,请刷新页面');

      // 此时可以尝试刷新页面
      Message({
        showClose: true,
        message: `Socket 发生了错误,请刷新页面`,
        type: 'error',

      })
    };
    return socket;
  }
}

function polling(socket, tid){
  console.log(` polling socket [${tid}] ... `, socket);
  try {
    if (socket.readyState === 3 || socket.readyState === 2) {
      // 已经断开
      return;
    }
    socket.send(JSON.stringify({msg: ''}));
    setTimeout(() => {
      polling(socket);
    }, waitTime);
  } catch (e) {
    // 无处理
    console.log(`>>> polling err `, e);
  }
}

export {
  getSocket
};
