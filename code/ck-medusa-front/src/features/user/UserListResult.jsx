import React from "react";
import {Card, Table, Alert, Button, Icon, Dropdown, Menu, Row, Col, Tag} from "antd";
import _ from "lodash";
import moment from "moment";
import authHelper from "../../authHelper";
import UserRelateRoleDetail from "./UserRelateRoleDetail";
import UserRelatePermDetail from "./UserRelatePermDetail";

const {HasPermission} = authHelper.pmsModules;

const pagination = {
  current: 1,
  pageSize: 10,
  defaultPageSize: 10,
  pageSizeOptions: ['5', '10', '20', '40'],
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: total => `共搜索到 ${total} 条数据`
};
const USER_STATUS_VALID = 0;
const USER_STATUS_INVALID = -2;

class UserListResult extends React.Component {

  state = {
    data: [],
    loading: false
  };

  onChange = (pagination) => {
    const page = {limit: pagination.pageSize, pageIndex: pagination.current};
    const newfilter = {...this.props.user.list.filter, ...page};
    this.props.onUserListFilterChange(newfilter);
    this.props.onUserListSearch(newfilter);
  };

  onExpandedRowRender = (record) => {
    // 标签组件
    return (
      <div>
        <Alert
          message={`描述： ${record.bak || ''}`}
          type="success"
          showIcon
        />
        <br />
        <Row gutter={16}>
          <Col span={12}>
            <Card title="已关联角色">
              <UserRelateRoleDetail {...this.props} record={record}/>
            </Card>
          </Col>
          <Col span={12}>
            <Card title="已关联权限">
              <UserRelatePermDetail {...this.props} record={record}/>
            </Card>
          </Col>
        </Row>
      </div>
    );
  };


  render() {
    const {list, onUserRelateRoleChange, onUserEditChange, onUserEditPwdChange, onUserStatusChange, onUserListSearch, onRoleSelectedListSearch} = this.props;

    const moreMenus = (record) => {
      return (
        <Menu>
          <Menu.Item>
            <a onClick={() => {
              onUserRelateRoleChange({
                visible: true, userId: record.userId, name: record.name, loginname: record.loginname
              });
              onRoleSelectedListSearch({userId: record.userId})
            }}>绑定角色</a>
          </Menu.Item>
        </Menu>
      );
    };

    const columns = [
      {
        title: 'ID',
        dataIndex: 'userId',
        key: 'userId',
        width: 90,
        sorter: true,
        sorter: (a, b) => a.wno - b.wno,
      }, {
        title: '工号',
        dataIndex: 'wno',
        key: 'wno',
        sorter: true,
        sorter: (a, b) => a.wno - b.wno,
      }, {
        title: '登录名',
        dataIndex: 'loginname',
        key: 'loginname',
      }, {
        title: '姓名',
        dataIndex: 'name',
        key: 'name',
      }, {
        title: '部门',
        dataIndex: 'organDTO.name',
        key: 'organDTO.name',
      }, {
        title: '状态',
        dataIndex: 'status',
        key: 'status',
        width: 100,
        render(text, record) {
          return record.status === USER_STATUS_VALID ? <Tag color="#87d068">启用</Tag> : <Tag color="#f50">停用</Tag>;
        }
      }, {
        title: '修改人',
        dataIndex: 'modifyName',
        key: 'modifyName',
        width: 150
      }, {
        title: '修改时间',
        dataIndex: 'modifyTime',
        key: 'modifyTime',
        width: 150,
        sorter: (a, b) => a.modifyTime - b.modifyTime,
        render(text, record) {
          if (record.modifyTime) {
            const mTime = moment(record.modifyTime);
            return (<div>{mTime.format('YYYY/MM/DD HH:mm:ss')}</div>);
          }
          return null;
        }
      }, {
        title: '操作',
        key: 'operation',
        width: 180,
        render(text, record) {
          let statusOper;
          switch (record.status) {
            case 0:
              statusOper = (
                <a onClick={() => {
                  onUserStatusChange(record.userId, USER_STATUS_INVALID, () => {
                    onUserListSearch(list.filter);
                  });
                }}
                >禁用</a>);
              break;
            default:
              statusOper = (
                <a onClick={() => {
                  onUserStatusChange(record.userId, USER_STATUS_VALID, () => {
                    onUserListSearch(list.filter);
                  })
                }}>启用</a>);
              break;
          }

          return (
            <HasPermission expr="auth:admin">
              <span>
              {statusOper}
              <span className="ant-divider"/>
              <a onClick={() => onUserEditChange({record: record, visible: true})}>编辑</a>
              <span className="ant-divider"/>
              <a onClick={() => onUserEditPwdChange({record: record, pwdVisible: true})}>密码</a>
              <span className="ant-divider"/>
              <Dropdown overlay={moreMenus({...record})} trigger={['hover']}>
              <a className="ant-dropdown-link">
                更多<Icon type="down"/>
              </a>
              </Dropdown>
            </span>
            </HasPermission>
          );
        }
      }
    ];

    const _pagination = {
      ...pagination,
      current: list.result.currentPage || list.filter.pageIndex,
      pageSize: list.filter.limit || 10,
      total: list.result.totalCount || 0
    };

    return (
      <div>
        <br />
        <HasPermission expr="auth:admin">
          <div>
            <Button
              type="primary"
              onClick={() => this.props.onUserEditChange({visible: true})}
            >添加用户
            </Button>
          </div>
        </HasPermission>
        <br />
        <Table
          columns={columns}
          expandedRowRender={this.onExpandedRowRender}
          dataSource={_.isNil(list.result) ? [] : list.result.dataList }
          loading={list.result.loading}
          pagination={_pagination}
          onChange={this.onChange}
          rowKey={record => record.userId}
        />
      </div>
    );
  }
}
export default UserListResult;

