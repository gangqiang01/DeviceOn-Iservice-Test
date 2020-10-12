package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.SolutionApp;

public interface ISolutionAppBean {

    public boolean insertSolutionApp(SolutionApp solutionApp);

    public boolean deleteSolutionAppByName(String name);

    public boolean deleteSolutionAppBySaid(Long said);

    public boolean deleteSolutionAppAll();

    public SolutionApp[] getSolutionAppAll();

    public SolutionApp getSolutionAppByName(String name);

    public boolean isExistSolutionAppByAppname(String appname);

    public boolean isExistSolutionAppByName(String name);

    public SolutionApp getSolutionAppBySaid(Long said);

    public boolean updateSolutionApp(SolutionApp solutionApp);
}
