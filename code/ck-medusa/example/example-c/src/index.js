import React from 'react';
import ReactDOM from 'react-dom';
import createBrowserHistory from 'history/lib/createBrowserHistory';
import { syncHistoryWithStore } from 'react-router-redux';
import { useRouterHistory } from 'react-router';
import './common/lib';
import Root from './Root';
import configureStore from './configureStore';
import { initCurrentMenuAction, menuSelectedAction } from './feature/common/menu/menuActions';
import authThings from './feature/general/login/authImportExample';

/* eslint-disable react/jsx-filename-extension */

const browserHistory = useRouterHistory(createBrowserHistory)({
  basename: __BASENAME__,
});
// 初始化状态, 如果需要的话，首屏渲染可用
// noinspection JSUnresolvedVariable
// eslint-disable-next-line no-undef
const initialState = window.__INITIAL_STATE__;
const store = configureStore(initialState, browserHistory);
const history = syncHistoryWithStore(browserHistory, store, {
  selectLocationState: state => state.router,
});
authThings.configChangeUrlHandler(history.push);
// 初始化时根据URL渲染菜单的选中状态，只解析到二级菜单
history.listen((location) => {
  if (location.action === 'POP') {
    const tmpArr = location.pathname.split('/');
    const len = tmpArr.length;
    let currentKey = 'home';
    let currentSubMenu = '';
    const navPath = [];
    if (len > 2) {
      currentKey = tmpArr.slice(2, len).join('/');
      currentSubMenu = tmpArr[1];
      navPath.push(currentKey, currentSubMenu);
    } else if (len === 2 && tmpArr[1]) {
      currentKey = tmpArr[1];
      navPath.push(currentKey);
    }
    store.dispatch(initCurrentMenuAction({ currentKey, currentSubMenu, navPath }));
  } else {
    const temp = location.pathname.split('/');
    const len = temp.length;
    const key = temp.slice(2, len).join('/');
    const keyPath = [temp[1], key];
    store.dispatch(menuSelectedAction({ key, keyPath }));
  }
});

// 渲染根节点
// noinspection JSUnresolvedFunction
// eslint-disable-next-line no-undef
const rootEl = document.getElementById('root');
// render for hot load
let render = () => {
  // noinspection Eslint
  const Routes = require('./Routes');
  const routes = <Routes history={history} store={store} />;
  ReactDOM.render(
    <Root
      history={history}
      store={store}
      routes={routes}
    />,
    rootEl
  );
};
// hot load 支持
if (module.hot) {
  const renderNormally = render;
  const renderException = (error) => {
    // noinspection Eslint
    const RedBox = require('redbox-react');
    ReactDOM.render(<RedBox error={error} />, rootEl);
  };
  render = () => {
    try {
      renderNormally();
    } catch (error) {
      // eslint-disable-next-line no-console
      console.error('error', error);
      renderException(error);
    }
  };
  module.hot.accept(['./Routes', './Root.jsx'], () => {
    render();
  });
}
render();
