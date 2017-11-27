import React, { PropTypes } from 'react';
import { Link } from 'react-router';

export default class NotFoundView extends React.Component {

  static propTypes = {};
  static defaultProps = {};

  render() {
    return (
      <div >
        <h1>404</h1>
        <p>木找到！ <Link to={'/'}>回到首页</Link></p>
      </div>
    );
  }
}
