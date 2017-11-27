/* eslint-disable react/jsx-filename-extension,global-require,import/newline-after-import */
import 'react-hot-loader/patch';
import React from 'react';
import ReactDOM from 'react-dom';
import { AppContainer } from 'react-hot-loader';
import createBrowserHistory from 'history/lib/createBrowserHistory';
import { syncHistoryWithStore } from 'react-router-redux';
import { useRouterHistory } from 'react-router';

import authHelper from './authHelper';
import configureStore from './configureStore';

const browserHistory = useRouterHistory(createBrowserHistory)();
const initialState = window.__INITIAL_STATE__;
const store = configureStore(initialState, browserHistory);
const history = syncHistoryWithStore(browserHistory, store, {
  selectLocationState: state => state.router,
});
// auth 集成配置地址变更的方法
authHelper.configChangeUrlHandler(history.push);
authHelper.configHistory(history);

const rootEl = document.getElementById('root');

const render = () => {
  const Routes = require('./Routes').default;
  const Root = require('./Root').default;
  const routes = <Routes history={history} store={store} />;
  ReactDOM.render(
    <AppContainer>
      <Root
        history={history}
        store={store}
        routes={routes}
      />
    </AppContainer>,
    rootEl
  );
};

// 初次启动 App
render();

// 热替换启动 App
if (module.hot) {
  module.hot.accept(['./Routes', './Root'], () => {
    render();
  });
}
