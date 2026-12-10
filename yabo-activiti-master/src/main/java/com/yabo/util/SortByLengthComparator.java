package com.yabo.util;


import java.util.Comparator;


import com.yabo.process.pagemodel.ProcessPageModel;

/**
 * @describer:
 * @author:haaland
 * @Date:2021/1/4
 * @Time:13:17
 */
public class SortByLengthComparator implements Comparator<ProcessPageModel> {
 
    @Override
    public int compare(ProcessPageModel var1, ProcessPageModel var2) {
    	if(var1.getName()==null||var2.getName()==null) {
    		return 1;
    	}
    	else if (var1.getName().length() > var2.getName().length()) {
            return 1;
        } else if (var1.getName().length() == var2.getName().length()&&var1.getVersion()>var2.getVersion()) {
            return 0;
        } else {
            return -1;
        }
    }
  
 
}
