const mutations = {
    changemessagecount(state, payload) {
        state.ishavemessage++
    },
    changemessagecount1(state, payload) {
        state.ishavemessage1++
    },
    changeisvisiblemessage(state, n) {

        state.isvisiblemessage++
    },
    changeclosevisiblemessage(state, n) {
        state.closevisiblemessage++
    }
};

export default mutations;
