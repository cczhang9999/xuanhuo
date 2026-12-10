<template>
    <div class="content-main">
      <micro-app-flow
        iframe
        disableScopecss
        router-mode='pure' 
        name='flow' 
        :url='url'
        default-page='/autoBuyConfParam'>
      </micro-app-flow>
    </div>
  </template>
  
  <script>
  
  export default {
    computed: {
      url() {
        // return 'http://172.31.140.11:8091'
        return 'https://xops-front-react.zfit999.com'
      },
    },

  };
  </script>
  