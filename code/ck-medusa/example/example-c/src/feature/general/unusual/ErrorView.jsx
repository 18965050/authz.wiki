import React, { PropTypes } from 'react';
import { Link } from 'react-router';

export default class ErrorView extends React.Component {

  static propTypes = {};
  static defaultProps = {};

  render() {
    return (
      <div >
        <h1>Error</h1>
        <p>重要问题，请保留现场，并反馈！！<Link to={'/'}>回到首页</Link></p>
      </div>
    );
  }
}
