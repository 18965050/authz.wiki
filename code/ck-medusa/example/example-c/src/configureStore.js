import { applyMiddleware, compose, createStore } from 'redux';
import { routerMiddleware } from 'react-router-redux';
import thunk from 'redux-thunk';
import rootReducer from './rootReducer';

export default function configureStore(initialState = {}, history) {
  const tempMiddles = [thunk, routerMiddleware(history)];

  let middleware;
  // noinspection JSUnresolvedVariable
  if (__DEV__) {
    if (__DEV__LOG__) {
      // 日志,必须放在最后一个
      // eslint-disable-next-line import/no-extraneous-dependencies,global-require
      const createLogger = require('redux-logger').createLogger;

      const logger = createLogger({
        diff: __DEV__LOG__DIFF__,
        duration: true,
      });
      tempMiddles.push(logger);
    }
    // 开发者工具，使用扩展（后期按需决定是否添加页面内 DevTools）
    // eslint-disable-next-line no-undef
    const devTools = window.devToolsExtension ? window.devToolsExtension() : f => f;
    // compose
    middleware = compose(applyMiddleware(...tempMiddles), devTools);
  } else {
    middleware = compose(applyMiddleware(...tempMiddles));
  }
  const store = createStore(rootReducer, initialState, middleware);

  if (module.hot) {
    module.hot.accept('./rootReducer', () => {
      // eslint-disable-next-line global-require
      const nextRootReducer = require('./rootReducer').default;

      store.replaceReducer(nextRootReducer);
    });
  }
  return store;
}
