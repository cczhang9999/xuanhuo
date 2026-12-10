


import ulList from './ulList.vue'
const components={
    ulList
}
export default {
    install(vue){
        Object.entries(components).forEach(([key,component])=>{
            vue.component(key,component)
        })
    }
}