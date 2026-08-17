import Vuex from 'vuex';
import Vue from 'vue';

Vue.use(Vuex);

export default new Vuex.Store({
  state: {
    user: JSON.parse(sessionStorage.getItem('emailUser') || 'null')
  },
  getters: {
    user: state => state.user
  },
  mutations: {
    SET_USER(state, user) {
      state.user = user;
      sessionStorage.setItem('emailUser', JSON.stringify(user));
    },
    LOGOUT(state) {
      state.user = null;
      sessionStorage.removeItem('emailUser');
    }
  },
  actions: {
    login({ commit }, user) {
      commit('SET_USER', user);
    },
    logout({ commit }) {
      commit('LOGOUT');
    }
  }
});
