import {
  Message
} from 'element-ui'
import {
  getToken,
} from '@/assets/js/auth'

// 专门为代理ws封装
const getSocket = (url, params, thirdUrl ,callback) => {
  let socket;

  if (typeof (WebSocket) === 'undefined') {
    console.log('您的浏览器不支持WebSocket');
  } else {
    console.log('您的浏览器支持WebSocket');
    socket = new WebSocket(url);
    let tid = new Date().getTime();
    let count = 0;
    if (params && params.wsts) {
      tid = params.wsts;
      delete params.wsts;
    }
    socket.onopen = function (a, b, c ) {

      console.log('Socket 已打开');
      if (count === 0) {
        let actions = params ? params : {};
        actions.token = getToken();
        actions.ts = tid;
        const dataObj = {
          paramMap:actions,
          thirdUrl: thirdUrl,
          code:"domain2"
        }
        dataObj['Auth-Token'] = getToken()
        socket.send(JSON.stringify(dataObj));
        count++;
      }
    };

    // 获得消息事件
    socket.onmessage = function (msg) {
      let info = msg.data
      if (info === 'ok') {
        return
      }
      else if (info === 'over') {
        console.log("websocket-over");
        socket.close()
        return;
      }
      else if (info === 'error') {
        Message({
          showClose: true,
          message: `websocket异常`,
          type: 'error',
        })
        console.log("websocket-异常");
        socket.close()
        return;
      }
      else if (info.bizType === 'WS_CHECK') { // 心跳不处理
        return;
      }
      if (info && typeof(info) === 'string') {
        if ((info.startsWith('{') && info.endsWith('}')) || (info.startsWith('[') && info.endsWith(']'))) {
          callback(JSON.parse(info));
        }
      }else{
        console.log(`未被callback处理的消息:${info}`)
      }
    };

    // 关闭事件
    socket.onclose = (ev) => {
      console.log("关闭websocket");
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

export {
  getSocket
};
