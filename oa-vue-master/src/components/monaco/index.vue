<template>
  <div id="monaco-editor-box">
    <div class="element-box">
        <div class="pre-box">
            <pre v-highlightjs="codes"><code></code></pre>
            <div style="height: 150px;"></div>
        </div>
        <div class="wordCloudBox-box" ref="element">
            <div ref='wordCloudBox' ></div> 
            <div style="height: 150px"></div>
        </div>
    </div>
  </div>
</template>

<script>
import myCloud from '@/assets/js/myCloud.js' 
export default {
    props: {
        codes: {
            type: String,
            default: function () {
                return "";
            }
        }
    },
    data () {
        return {
            dom: null,
        }
    },
    methods: {
        //生成词云
      getWordCloud(wordList){
        let height = this.$refs['element'].offsetHeight;
        let width = this.$refs['element'].offsetWidth;
        let wordOption = {  
            wordList, 
            size:[width,height],  // 盒子的宽高
            svgElement: this.$refs['wordCloudBox']  //使用ref选择节点
        }
        myCloud(wordOption,this.getArticleList,this.dom)
      },
      getcloud () {
        this.$nextTick(() => {
            setTimeout(()=>{
                let codes = this.codes.split(';')
                let arr = []
                codes.map(item=>{
                    if (item.replace(/\b\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}\b/g, "").includes('#')) {
                        arr.push({
                            size: Math.floor(Math.random() * (30 - 12 + 1)) + 12,
                            text: item.replace(/\b\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}\b/g, "").replace('#','')
                        })
                    }
                })
                console.log({arr,codes})
                arr.map(item=>{
                    item.text = item.text.slice(0, item.text.lastIndexOf("\n "));
                })
                this.getWordCloud(arr)
            },600)
        })
      }
    },
    watch: {
        codes: function (newValue) {
            this.dom = this.$refs['wordCloudBox']
            this.getcloud()
        },
    }
}
</script>

<style lang="scss" scoped>
#monaco-editor-box {
    width: 100%;
    height: calc(100vh - 90px);
    padding-bottom: 45px;
    .element-box {
        width: 100%;
        height: 100%;
        display: flex;
        overflow: auto;
        .pre-box {
            width: 50%;
            height: 100%;
        }
        .wordCloudBox-box {
            width: 50%;
            height: 100%;
        }
    }
}
</style>


