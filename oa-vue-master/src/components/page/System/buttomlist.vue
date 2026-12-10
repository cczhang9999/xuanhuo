<template>
    <div class="content-main">
      <micro-app-flow
        iframe
        disableScopecss
        router-mode='pure' 
        name='flow' 
        :url='url'
        default-page='/buttonlist'>
      </micro-app-flow>
    </div>
  </template>
  
  <script>
  
  export default {
    computed: {
      url() {
        return 'https://xops-front-react.zfit999.com'
      },
    },
  };
  </script>

  