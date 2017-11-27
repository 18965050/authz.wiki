import React, { PropTypes } from 'react';
import { Router, Route, IndexRedirect } from 'react-router';

import TestView from './feature/general/unusual/TestView';
import CommonErrorView from './feature/general/unusual/CommonUnusualView';
import ErrorView from './feature/general/unusual/ErrorView';
import NotFoundView from './feature/general/unusual/NotFoundView';

import CoreLayout from './feature/common/coreLayout/CoreLayout';
import HomeView from './feature/general/home/HomeView';

import authThings from './feature/general/login/authImportExample';

const LoginRoute = authThings.Route;
const requireAuth = authThings.requireAuth;

/**
 * 系统路由
 */
export default class Routes extends React.Component {

  static propTypes = {
    history: PropTypes.object.isRequired,
    store: PropTypes.object,
  };

  render() {
    return (
      <Router history={this.props.history}>
        <Route path="/" component={CoreLayout}>
          <IndexRedirect to="/test" />
          <Route path="/test" component={TestView} />
          <Route path="home" component={HomeView} onEnter={requireAuth} />
        </Route>
        {LoginRoute}
        <Router component={CommonErrorView}>
          <Route path="/error" component={ErrorView} />
          <Route path="*" component={NotFoundView} />
        </Router>
      </Router>
    );
  }
}
