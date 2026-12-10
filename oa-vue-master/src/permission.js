import Vue from "vue";
import router from "./router";
import cVer from "./ver";
import { getToken, removeToken, setToken } from "./assets/js/auth"; // get token from cookie
// import axios from "./assets/js/ajax";

import config from "./assets/js/baseUrl";
import loginTools, { createLocalDemoLoginData } from "@/utils/newLogin.js"; // 2022-06-30
import { localDemoAuthEnabled } from "@/utils/localDemoAuth";

const whiteList = ["/login"]; // no redirect whitelist

function remove(url) {
  return new Promise(function(resolve, reject) {
    sessionStorage.removeItem("hasGetRules");
    sessionStorage.removeItem("user");
    sessionStorage.removeItem("ms_username");
    removeToken();
    resolve();
  });
}

let count = 0;
let lastTime = 0;

router.beforeEach(async (to, from, next) => {
  if (localDemoAuthEnabled) {
    setToken("local-demo-token");
    const demoUser = createLocalDemoLoginData();
    sessionStorage.setItem("ms_username", demoUser.user.name);
    sessionStorage.setItem("user", JSON.stringify(demoUser));
    sessionStorage.setItem("hasGetRules", "true");
    if (to.path === "/login") {
      next({ path: "/home/GetHomeInfo" });
    } else {
      next();
    }
    return;
  }

  setTimeout(()=>{
    // 脱离当前线程调用 2022-12-28
    cVer.tryVer();
  }, 1);
  let token = getToken("token");
  if (!token) {
    remove().then(() => {
      window.location.href = config.ssoUrl;
    });
  } else if (to.path == "/login" && token) {
    remove().then(() => {
      window.location.href = config.ssoUrl;
    });
  } else {
    if (!sessionStorage.getItem("hasGetRules")) {
      let now = new Date().getTime();
      if ((now - lastTime) < 2000) {
        // 2sÄÚ£¬²»³¬¹ý3´Î
        if (count > 3) {
          return;
        }
        count++;
      }
      lastTime = now;
      // get(Vue.prototype.baseURL + Vue.prototype.site.index).then((res) => {
      //   sessionStorage.setItem("ms_username", res.object.user.name);
      //   sessionStorage.setItem("user", JSON.stringify(res.object));
      //   sessionStorage.setItem("hasGetRules", true);
      //   next();
      // });
      // 变更授权方式 200-06-30
      loginTools.getLoginData(Vue.prototype, (loginData)=>{
        sessionStorage.removeItem("ms_username");
        sessionStorage.removeItem("user");
        sessionStorage.setItem("ms_username", loginData.user.name);
        sessionStorage.setItem("user", JSON.stringify(loginData));
        sessionStorage.setItem("hasGetRules", true);
        next();
      });
    } else {
      next();
    }
  }

});

router.afterEach(() => {
  // finish progress bar
  // NProgress.done()
});
