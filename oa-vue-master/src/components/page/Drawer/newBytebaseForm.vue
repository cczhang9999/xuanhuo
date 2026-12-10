<template>
    <div class="content-main">
      <micro-app-flow
        router-mode='pure' 
        name='react' 
        :url='url'
        default-page='/oa'>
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
        return 'https://xops-front-react.zfit999.com/oa/'
      },
    },
    created(){
    }
  };
  </script>
  <style scoped>
  .scope-botton {
    margin-bottom: 10px;
  }
  </style>
  