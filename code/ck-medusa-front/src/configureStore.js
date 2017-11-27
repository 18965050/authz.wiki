/* eslint-disable import/newline-after-import,global-require */
import { applyMiddleware, compose, createStore } from 'redux';
import { routerMiddleware } from 'react-router-redux';
import thunk from 'redux-thunk';
import rootReducer from './redux/reducers';

export default function configureStore(initialState = {}, history) {
  const tempMiddles = [thunk, routerMiddleware(history)];

  let middleware;
  if (process.env.NODE_ENV === 'development') {
    // 日志,必须放在最后一个
    // eslint-disable-next-line import/no-extraneous-dependencies
    const createLogger = require('redux-logger').createLogger;
    const logger = createLogger({
      diff: true,
    });
    tempMiddles.push(logger);
    // 开发者工具，使用扩展（后期按需决定是否添加页面内 DevTools）
    const devTools = window.devToolsExtension ? window.devToolsExtension() : f => f;
    // compose
    middleware = compose(applyMiddleware(...tempMiddles), devTools);
  } else {
    middleware = compose(applyMiddleware(...tempMiddles));
  }
  const store = createStore(rootReducer, initialState, middleware);

  if (module.hot) {
    module.hot.accept('./redux/reducers', () => {
      const nextRootReducer = require('./redux/reducers').default;
      store.replaceReducer(nextRootReducer);
    });
  }
  return store;
}
