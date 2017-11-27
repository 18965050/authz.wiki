import React from "react";
import _ from "lodash";
import {Tag, Row, Col} from "antd";
import {getSelectedRoleList} from '../../api/user';

export default class UserRelateRoleDetail extends React.Component {

  state = {
    roles: []
  };

  componentWillMount() {
    const {record} = this.props;
    this.querySelectedRoleList(record.userId, (err) => {
      if (err) {
        console.log(err);
      }
    });
  }

  querySelectedRoleList = (userId, callback) => {

    const promise = new Promise((resolve, reject) => {
      if (!userId) {
        reject(new Error('userId不能为空。'));
      }
      getSelectedRoleList({data: {userId}},
        (ret) => {
          this.setState({roles: ret});
          if (ret.totalCount > 0) {
            reject(new Error(`${value}已被占用`))
          } else {
            resolve()
          }
        }
      );
    });
    promise.then(
      suc => callback(),
      err => callback(err),
    );
  };

  render() {
    // 标签组件
    const getTagsComp = (list) => {
      let total;
      let selectedItemTags = null;
      if (_.isEmpty(list)) {
        total = 0;
      } else {
        total = list.length;
        selectedItemTags = list.map((item) => {
          return (
            <Tag
              key={item.roleId}
              color="#108ee9"
            >
              {item.name}
            </Tag>
          );
        });
      }

      return (
        <Row>
          <Col>
            <h5>
              用户有 {total} 个角色
            </h5>
            <br />
            {selectedItemTags}
          </Col>
        </Row>
      );
    };

    return (
      <div>
        {getTagsComp(this.state.roles)}
      </div>
    );
  }
}
