package com.laundrylink.bl.controller;

import com.laundrylink.bl.model.*;import com.laundrylink.db.dao.StaffUseCaseDAO;import java.util.*;
/** Read-only daily workload controller. */
public class DailyOrdersController { private final StaffUseCaseDAO dao=new StaffUseCaseDAO(); private void staffOnly(){User u=AppSession.getInstance().getCurrentUser();if(u==null||u.getRole()!=Role.STAFF)throw new SecurityException("Staff access is required.");}public List<Map<String,Object>> list(String status,String search){staffOnly();return dao.daily(status==null?"":status,search==null?"":search.trim());}public List<Map<String,Object>> details(int orderId){staffOnly();return dao.dailyDetails(orderId);}}
