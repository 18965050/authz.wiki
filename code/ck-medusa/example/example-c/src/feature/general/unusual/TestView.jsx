import React from 'react';

import authThing from '../login/authImportExample';

const { HasPermission, LackPermission } = authThing.pmsModules;

export default class TestView extends React.Component {

  render() {
    return (
      <div>
        <HasPermission expr="user:add:1">
          <span>HasPermission user:add:1  ~~</span>
          <br />
        </HasPermission>
        <LackPermission expr="user:add:1">
          LackPermission user:add:1
          <br />
        </LackPermission>
        <HasPermission expr="pms:list">
          <span>HasPermission pms:list</span>
          <span>HasPermission pms:list</span>
          <br />
        </HasPermission>
        <LackPermission expr="pms:list">
          LackPermission pms:list
        </LackPermission>
      </div>
    );
  }
}
