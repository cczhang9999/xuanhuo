<template>
    <div class="content-main">
      <micro-app-flow
        iframe
        disableScopecss
        router-mode='pure' 
        name='flow' 
        :url='url'
        default-page='/groupList'>
      </micro-app-flow>
    </div>
  </template>
  
  <script>
  
  export default {
    data: function () {
      return {
  
      };
    },
    computed: {
      url() {
        return 'http://172.31.140.11:8090'
        return 'https://xops-front-react.zfit999.com'
      },
    },
  };
  </script>
  <style scoped>
  .scope-botton {
    margin-bottom: 10px;
  }
  </style>
  