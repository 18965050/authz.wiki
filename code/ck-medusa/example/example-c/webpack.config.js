/* eslint-disable import/no-extraneous-dependencies */
const webpack = require('atool-build/lib/webpack');
const CopyWebpackPlugin = require('copy-webpack-plugin');
const CleanWebpackPlugin = require('clean-webpack-plugin');

// eslint-disable-next-line
module.exports = function (webpackConfig) {
  webpackConfig.babel.plugins.push(['antd', {
    // libraryName: 'antd',
    style: 'css', // if true, use less
  }]);
  webpackConfig.babel.plugins.push('lodash');

  const dev = process.env.NODE_ENV === 'development' || process.argv.findIndex(arg => arg.includes('hmr')) > 0;
  if (dev) {
    // eslint-disable-next-line
    console.log('开发环境，全局变量 __DEV__ 设置为 true');
    // webpack hot load path
    // eslint-disable-next-line no-param-reassign
    webpackConfig.output = Object.assign({}, webpackConfig.output, {
      publicPath: '/',
    });
  }

  // noinspection JSUnresolvedFunction
  webpackConfig.plugins.push(
    new webpack.DefinePlugin({
      __DEV__: JSON.stringify(dev),
      __BASENAME__: JSON.stringify(process.env.BASENAME || ''),
      __DEV__LOG__: false, // 耗时原因，默认 redux-logger 日志关闭，可自行开启。
      __DEV__LOG__DIFF__: true, // 日志默认展示 diff。（目前为实验功能，正确性和性能有影响，可选择关闭）。
      __DEV__IMMUTABLE_CHECK__: true, // 默认开发环境数据不可变检查开启，防止代码编写错误修改数据。非常耗时，如果影响开发，可选择关闭。
    })
  );
  if (!dev) {
    webpackConfig.plugins.push(
      new CopyWebpackPlugin([
        { from: 'index.html' },
      ])
    );
    webpackConfig.plugins.push(
      new CleanWebpackPlugin(['dist'])
    );
  }

  // noinspection JSUnresolvedVariable
  console.log(JSON.stringify(webpackConfig));

  return webpackConfig;
};
