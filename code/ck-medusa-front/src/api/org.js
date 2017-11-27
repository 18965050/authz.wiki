import API from "../common/apiutils";

export const getOrgList = API.createFetchJson({
  url: '/org/list',
  method: API.METHODS.GET,
});
